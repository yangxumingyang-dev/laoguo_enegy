package com.unicom.iotdatahandleservice.application.handler.impl;

import com.unicom.iotdatahandleservice.application.handler.IDeviceMsgHandler;
import com.unicom.iotdatahandleservice.application.utils.DataStorageProcess;
import com.unicom.iotdatahandleservice.application.utils.DataValueProcess;
import com.unicom.iotdatahandleservice.domain.model.device.DevEntity;
import com.unicom.iotdatahandleservice.domain.model.device.PropSet;
import com.unicom.iotdatahandleservice.domain.model.device.PropUnit;
import com.unicom.iotdatahandleservice.domain.model.message.*;
import com.unicom.iotdatahandleservice.domain.model.storage.DevRecordUnit;
import com.unicom.iotdatahandleservice.domain.service.DevEntityFactory;
import com.unicom.iotdatahandleservice.domain.service.TSDBDevVarFactory;
import jakarta.annotation.Resource;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;


/**
 * 下发消息处理类
 *
 * @author GuoHuixu
 */
@Component
public class SysCmdMsgHandler implements IDeviceMsgHandler {

    @Resource
    private DevEntityFactory devEntityFactory;

    @Resource
    private DataValueProcess dataValueProcess;

    @Resource
    private DataStorageProcess dataStorageProcess;

    @Resource
    private TSDBDevVarFactory tsdbDevVarFactory;

    @Override
    public void handle(@NotNull DevMsg devMsg, DevRecordUnit devRecordUnit) {

        System.out.println(String.format("SysMsg<%s> handle time: ", devMsg.getDevMsgType().getMessage()) + System.currentTimeMillis());
        switch (devMsg.getDevMsgType()) {
            case DEVICE_CONFIG -> {
                DevConfigMsg devConfigMsg = (DevConfigMsg) devMsg;
                DevConfigCmd devConfigCmd = devConfigMsg.getDevConfigCmd();
                //与自身及devConfigCmd.updateFinishedCheck中的代码块形成互锁
                synchronized (devConfigMsg.getDevConfigCmd()) {
                    //如果已经处理完成（说明处理时间超时），该消息丢弃
                    if (devConfigCmd.isCheckFinished()) {
                        return;
                    }
                    String devLabel = devConfigMsg.getDeviceLabel();
                    switch (devConfigMsg.getCmdMode()) {
                        case PUT -> {
                            DevEntity devEntity = devEntityFactory.put(devConfigMsg.getDevConfig());
                            tsdbDevVarFactory.put(devEntity);
                        }
                        case REMOVE -> devEntityFactory.remove(devLabel);
                    }
                    devConfigCmd.getDevConfigResultMap().put(devLabel, DevConfigCmd.ConfigResult.CONFIG_SUCCESS);
                    devConfigCmd.getHandlingDevConfigs().remove(devLabel);
                    devConfigCmd.updateFinishedCheck(false);
                }
            }
            case PROPERTY_SET_REPLY -> {
                PropSetReplyMsg propSetReplyMsg = (PropSetReplyMsg) devMsg;
                PropSetMsg propSetMsg = propSetReplyMsg.getDevEntity().getPropSetMsg();
                if (!propSetMsg.getMessageId().equals(propSetReplyMsg.getMessageId())) {
                    return;
                }
                if (propSetReplyMsg.getResult().equals("success")) {
                    propSetMsg.getPropSetResultMap().replaceAll((propLabel, setResult) -> {
                        if (setResult == PropSetMsg.SetResult.NONE_EXIST) {
                            return PropSetMsg.SetResult.NONE_EXIST;
                        } else {
                            return PropSetMsg.SetResult.SEND_SUCCESS;
                        }
                    });
                    propSetMsg.getSendingPropUnits().clear();
                }
                propSetMsg.propSetFinishedCheck(true);
            }
            case PROPERTY_SET -> {
                PropSetMsg propSetMsg = (PropSetMsg) devMsg;
                DevEntity devEntity = devMsg.getDevEntity();
                //判断当前属性是否有下发命令正在执行，有则舍弃（此种情况不会发生）
                if (devEntity.getPropSetMsg() == null) {
                    //属性下发已结束（超时截止），无需继续执行
                    return;
                }
                propSetMsg.getPropSetMap().forEach((propLabel, propValue) -> {
                    //判断消息属性是否在设备处理实体的属性字典中，不在舍弃
                    if (!devEntity.getPropMap().containsKey(propLabel)) {
                        propSetMsg.getPropSetResultMap().put(propLabel, PropSetMsg.SetResult.NONE_EXIST);
                        return;
                    }
                    //判断消息属性值是否为空，为空舍弃
                    if (propValue == null) {
                        propSetMsg.getPropSetResultMap().put(propLabel, PropSetMsg.SetResult.WRONG_VALUE);
                        return;
                    }
                    //判断消息属性值格式是否正确，错误舍弃
                    PropUnit propUnit = devEntity.getPropMap().get(propLabel);
                    Object dataValue = dataValueProcess.dataProcess(propUnit.getPropConfigData().getDataFormat(), propValue);
                    if (dataValue == null) {
                        propSetMsg.getPropSetResultMap().put(propLabel, PropSetMsg.SetResult.WRONG_VALUE);
                        return;
                    }
                    switch (propUnit.getPropConfigData().getPropSource()) {
                        case MANUAL -> {
                            propUnit.setTimestamp(propSetMsg.getMsgTimeStamp());
                            propUnit.setCurrentValue(dataValue);
                            dataStorageProcess.storeValueProcess(devRecordUnit,propUnit);
                            propSetMsg.getPropSetResultMap().put(propLabel, PropSetMsg.SetResult.SEND_SUCCESS);
                        }
                        case DEVICE -> {
                            propSetMsg.getSendingPropUnits().add(propUnit);
                            PropSet propSet = new PropSet();
                            propSet.setValue(propValue);
                            propUnit.setPropSet(propSet);
                        }
                    }
                });
                propSetMsg.propSetFinishedCheck(false);
            }
            case PROPERTY_SET_TIMEOUT_CHECK -> {
                PropSetTimeoutCheckMsg propSetTimeoutCheckMsg = (PropSetTimeoutCheckMsg) devMsg;
                propSetTimeoutCheckMsg.getPropSetMsg().propSetFinishedCheck(true);
            }
        }
    }
}
