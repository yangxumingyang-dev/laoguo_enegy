package com.unicom.iotdatahandleservice.application.handler.impl;

import cn.hutool.core.collection.CollUtil;
import com.unicom.iotdatahandleservice.application.handler.IDeviceMsgHandler;
import com.unicom.iotdatahandleservice.application.utils.DataStorageProcess;
import com.unicom.iotdatahandleservice.application.utils.DataValueProcess;
import com.unicom.iotdatahandleservice.domain.model.dataformat.DataFormat;
import com.unicom.iotdatahandleservice.domain.model.device.*;
import com.unicom.iotdatahandleservice.domain.model.message.*;
import com.unicom.iotdatahandleservice.domain.model.storage.DevRecordUnit;
import jakarta.annotation.Resource;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 实时上报消息处理类
 *
 * @author GuoHuixu
 */
@Component
public class RealtimeMsgHandler implements IDeviceMsgHandler {

    @Resource
    private DataValueProcess dataValueProcess;

    @Resource
    private DataStorageProcess dataStorageProcess;

    @Override
    public void handle(@NotNull DevMsg devMsg, DevRecordUnit devRecordUnit) {

        DevEntity devEntity = devMsg.getDevEntity();
        RealtimeReportMsg realtimeReportMsg;
        switch (devMsg.getDevMsgType()) {
            case STATUS_REPORT -> {
                //将运行状态上报消息转换为实时上报消息
                realtimeReportMsg = new RealtimeReportMsg();
                StatusReportMsg statusReportMsg = (StatusReportMsg) devMsg;
                MsgPropUnit msgPropUnit = new MsgPropUnit();
                msgPropUnit.setPropLabel("running_status");
                msgPropUnit.setTimestamp(devMsg.getMsgTimeStamp());
                msgPropUnit.setCurrentValue(statusReportMsg.getRunningStatus().getMessage());
                realtimeReportMsg.getMsgPropUnits().add(msgPropUnit);
            }
            default -> realtimeReportMsg = (RealtimeReportMsg) devMsg;
        }

        //属性处理
        for (MsgPropUnit msgPropUnit : realtimeReportMsg.getMsgPropUnits()) {
            //判断消息属性是否在设备处理实体的属性字典中，不在舍弃
            if (!devEntity.getPropMap().containsKey(msgPropUnit.getPropLabel())) {
                continue;
            }

            PropUnit propUnit = devEntity.getPropMap().get(msgPropUnit.getPropLabel());
            //属性和属性值是否为空检查
            if (this.propEmptyCheck(devEntity, msgPropUnit)) {
                continue;
            }

            //属性时间戳是否为最新检查
            TimeCheckEnum timeCheckResult = this.propTimeCheck(propUnit, msgPropUnit);
            //时间戳与上一时刻相等舍弃
            if (timeCheckResult == TimeCheckEnum.SAME_TIME) {
                continue;
            } else msgPropUnit.setNewTimeFlag(timeCheckResult == TimeCheckEnum.NEW_TIME);

            //属性值处理
            ValueProcessEnum valueProcessResult = this.propValueProcess(propUnit, msgPropUnit);
            if (valueProcessResult == ValueProcessEnum.WRONG_VALUE) {
                continue;
            } else if (valueProcessResult == ValueProcessEnum.VALUE_STORAGE) {
                dataStorageProcess.storeValueProcess(devRecordUnit, propUnit, msgPropUnit);
            }

            //下发消息是否成功判定
            PropSet propSet = propUnit.getPropSet();
            String propLabel = propUnit.getPropConfigData().getPropLabel();
            if (propSet != null) {
                PropSetMsg propSetMsg = devEntity.getPropSetMsg();
                if (propSetMsg != null) {
                    if (dataValueProcess.valueEqualCheck(propUnit, propSet)) {
                        propSetMsg.getPropSetResultMap().put(propLabel, PropSetMsg.SetResult.SEND_SUCCESS);
                    } else {
                        propSetMsg.getPropSetResultMap().put(propLabel, PropSetMsg.SetResult.SEND_TIMEOUT);
                    }
                    propSetMsg.getSendingPropUnits().remove(propUnit);
                }
                propUnit.setPropSet(null);
                devEntity.getPropSetMsg().propSetFinishedCheck(false);
            }
        }

        //事件处理
        for (MsgEventUnit msgEventUnit : realtimeReportMsg.getMsgEventUnits()) {
            //判断消息事件是否在设备处理实体的事件字典中，不在舍弃
            if (!devEntity.getEventMap().containsKey(msgEventUnit.getEventLabel())) {
                continue;
            }

            //属性和属性值是否为空检查
            if (this.eventEmptyCheck(devEntity, msgEventUnit)) {
                continue;
            }

            EventUnit eventUnit = devEntity.getEventMap().get(msgEventUnit.getEventLabel());
            //eventUnit.setMsgEventUnit(msgEventUnit);
            //属性时间戳是否为最新检查
            msgEventUnit.setNewTimeFlag(false);
            TimeCheckEnum timeCheckResult = this.eventTimeCheck(eventUnit, msgEventUnit);
            //时间戳与上一时刻相等舍弃
            if (timeCheckResult == TimeCheckEnum.SAME_TIME) {
                continue;
            } else if (timeCheckResult == TimeCheckEnum.NEW_TIME) {
                msgEventUnit.setNewTimeFlag(true);
            }

            //事件值处理
            ValueProcessEnum valueProcessResult = this.eventValueProcess(eventUnit, msgEventUnit);
            if (valueProcessResult == ValueProcessEnum.WRONG_VALUE) {
                continue;
            } else if (valueProcessResult == ValueProcessEnum.VALUE_STORAGE) {
                dataStorageProcess.storeValueProcess(devRecordUnit, eventUnit, msgEventUnit);
            }
        }
    }

    /**
     * 属性和属性值是否为空检查
     * @param devEntity 设备实体
     * @param msgPropUnit 上报消息属性单元
     * @return true-属性或属性值为空；false-属性和属性值均为非空
     */
    private boolean propEmptyCheck(@NotNull DevEntity devEntity, @NotNull MsgPropUnit msgPropUnit) {
        //判断消息属性值是否为空，为空舍弃
        if (msgPropUnit.getCurrentValue() == null) {
            return true;
        }
        return false;
    }

    /**
     * 属性时间戳是否为最新检查
     * @param propUnit 属性实体
     * @param msgPropUnit 上报消息属性单元
     * @return 属性时间戳是否为最新检查结果
     */
    private TimeCheckEnum propTimeCheck(@NotNull PropUnit propUnit, @NotNull MsgPropUnit msgPropUnit) {
        long lastPropTimestamp = propUnit.getTimestamp();
        long msgPropTimestamp = msgPropUnit.getTimestamp();
        if (msgPropTimestamp == lastPropTimestamp) {
            return TimeCheckEnum.SAME_TIME;
        } else if(msgPropTimestamp > lastPropTimestamp) {
            return TimeCheckEnum.NEW_TIME;
        } else {
            return TimeCheckEnum.OLD_TIME;
        }
    }

    /**
     * 属性值处理
     * @param propUnit 属性实体
     * @param msgPropUnit 上报消息属性值实体
     * @return 属性值处理结果
     */
    private ValueProcessEnum propValueProcess(@NotNull PropUnit propUnit, @NotNull MsgPropUnit msgPropUnit) {
        boolean newTimeFlag = msgPropUnit.isNewTimeFlag();
        DataFormat dataFormat = propUnit.getPropConfigData().getDataFormat();
        //添加关联关系
        propUnit.setMsgPropUnit(msgPropUnit);
        switch (propUnit.getPropConfigData().getStorageMode()) {
            case NO_STORAGE -> {
                //只有在新时间戳和作为算法输入参数的情况下，才进行数据处理
                if (newTimeFlag) {
                    msgPropUnit.setCurrentValue(dataValueProcess.dataProcess(dataFormat, msgPropUnit.getCurrentValue()));
                    if (msgPropUnit.getCurrentValue() == null) {
                        return ValueProcessEnum.WRONG_VALUE;
                        //如果时间戳为新，且不作为算法输出的情况下，更新属性时间戳及属性当前值
                    } else {
                        propUnit.setTimestamp(msgPropUnit.getTimestamp());
                        propUnit.setCurrentValue(msgPropUnit.getCurrentValue());
                    }
                }
                return ValueProcessEnum.VALUE_NO_STORAGE;
            }
            case CONTINUOUS, METABOLIC -> {
                msgPropUnit.setCurrentValue(dataValueProcess.dataProcess(dataFormat, msgPropUnit.getCurrentValue()));
                if (msgPropUnit.getCurrentValue() == null) {
                    return ValueProcessEnum.WRONG_VALUE;
                } else {
                    propUnit.setTimestamp(msgPropUnit.getTimestamp());
                    propUnit.setCurrentValue(msgPropUnit.getCurrentValue());
                }
                return ValueProcessEnum.VALUE_STORAGE;
            }
            default -> {
                return ValueProcessEnum.WRONG_VALUE;
            }
        }
    }

    /**
     * 事件和事件值是否为空检查
     * @param devEntity 设备实体
     * @param msgEventUnit 上报消息事件单元
     * @return true-事件或事件值为空；false-事件和事件值均为非空
     */
    private boolean eventEmptyCheck(@NotNull DevEntity devEntity, @NotNull MsgEventUnit msgEventUnit) {
        //判断消息事件值和变量值组是否为空，为空舍弃
        if (CollUtil.isEmpty(msgEventUnit.getMsgItemMap())) {
            return true;
        }
        return false;
    }

    /**
     * 事件时间戳是否为最新检查
     * @param eventUnit 事件实体
     * @param msgEventUnit 上报消息事件单元
     * @return 事件时间戳是否为最新检查结果
     */
    private TimeCheckEnum eventTimeCheck(@NotNull EventUnit eventUnit, @NotNull MsgEventUnit msgEventUnit) {
        long lastEventTimestamp = eventUnit.getTimestamp();
        long msgEventTimestamp = msgEventUnit.getTimestamp();
        if (msgEventTimestamp == lastEventTimestamp) {
            return TimeCheckEnum.SAME_TIME;
        } else if (msgEventTimestamp > lastEventTimestamp) {
            return TimeCheckEnum.NEW_TIME;
        } else {
            return TimeCheckEnum.OLD_TIME;
        }
    }

    /**
     * 事件值处理
     * @param eventUnit 事件实体
     * @param msgEventUnit 上报消息事件值实体
     * @return 事件值处理结果
     */
    private ValueProcessEnum eventValueProcess(@NotNull EventUnit eventUnit, @NotNull MsgEventUnit msgEventUnit) {

        boolean newTimeFlag = msgEventUnit.isNewTimeFlag();
        switch (eventUnit.getEventConfigData().getStorageMode()) {
            case NO_STORAGE -> {
                //只有在新时间戳和作为算法输入参数的情况下，才进行数据处理
                if (newTimeFlag) {
                    //数据解析有问题，返回
                    if (this.eventItemMapProcess(eventUnit, msgEventUnit)) {
                        return ValueProcessEnum.WRONG_VALUE;
                        //如果时间戳为新，且不作为算法输出的情况下，更新事件时间戳及事件每个数据项的当前值
                    } else {
                        dataValueProcess.eventUnitSet(eventUnit, msgEventUnit);
                    }
                }
                return ValueProcessEnum.VALUE_NO_STORAGE;
            }
            //事件没有METABOLIC的存储模式，如果设成METABOLIC，按CONTINUOUS处理
            case CONTINUOUS, METABOLIC -> {
                if (this.eventItemMapProcess(eventUnit, msgEventUnit)) {
                    return ValueProcessEnum.WRONG_VALUE;
                } else if (newTimeFlag) {
                    dataValueProcess.eventUnitSet(eventUnit, msgEventUnit);
                    /*eventUnit.setTimestamp(msgEventUnit.getTimestamp());
                    msgEventUnit.getMsgItemMap().forEach((itemLabel, itemValue) ->
                            eventUnit.getItemMap().get(itemLabel).setCurrentValue(itemValue));*/
                }
                return ValueProcessEnum.VALUE_STORAGE;
            }
            default -> {
                return ValueProcessEnum.WRONG_VALUE;
            }
        }
    }

    /**
     * 事件数据项集合处理
     * @param eventUnit 事件实体
     * @param msgEventUnit 上报消息事件值实体
     * @return true-事件全部元素值均为空；false-事件全部元素值不全为空
     */
    private boolean eventItemMapProcess(@NotNull EventUnit eventUnit, @NotNull MsgEventUnit msgEventUnit) {
        boolean eventValueNull = true;
        //处理消息事件单元中所有数据项单元的值
        for (Map.Entry<String, ItemUnit> entry : eventUnit.getItemMap().entrySet()) {
            String itemLabel = entry.getKey();
            ItemUnit itemUnit = entry.getValue();
            MsgItemUnit msgItemUnit = msgEventUnit.getMsgItemMap().get(itemLabel);
            if (msgItemUnit == null) {
                //消息事件的数据项可能与事件单元中的不完全吻合，事件单元中有而消息事件中没有，则为其进行添加，值为null即可。
                MsgItemUnit nullMsgItemUnit = new MsgItemUnit(null);
                msgEventUnit.getMsgItemMap().put(itemLabel, nullMsgItemUnit);
                //添加关联关系
                itemUnit.setMsgItemUnit(nullMsgItemUnit);
                nullMsgItemUnit.setMsgEventUnit(msgEventUnit);
            } else {
                //添加关联关系
                //msgItemUnit.setItemUnit(itemUnit);
                msgItemUnit.setMsgEventUnit(msgEventUnit);
                itemUnit.setMsgItemUnit(msgItemUnit);
                //数据项值处理
                msgItemUnit.setCurrentValue(dataValueProcess.dataProcess(itemUnit.getItemConfigData().getDataFormat(), msgItemUnit.getCurrentValue()));
                if (msgItemUnit.getCurrentValue() != null) {
                    eventValueNull = false;
                }
            }
        }
        //数据项的值全为null，则意味着该事件数据格式不合法。
        return eventValueNull;
    }

    /**
     * 属性/事件时间戳是否为最新检查结果
     * SAME_TIME：时间戳与上一时刻一致；NEW_TIME：时间戳比上一时刻新；OLD_TIME：时间戳比上一时刻旧
     * @author GuoHuixu
     */
    private enum TimeCheckEnum {
        SAME_TIME,
        NEW_TIME,
        OLD_TIME
    }

    /**
     * 属性/事件值处理结果
     * WRONG_VALUE：变量值解析异常；VALUE_STORAGE：变量值需要存储；VALUE_NO_STORAGE：变量值无需存储
     * @author GuoHuixu
     */
    private enum ValueProcessEnum {
        WRONG_VALUE,
        VALUE_STORAGE,
        VALUE_NO_STORAGE
    }
}
