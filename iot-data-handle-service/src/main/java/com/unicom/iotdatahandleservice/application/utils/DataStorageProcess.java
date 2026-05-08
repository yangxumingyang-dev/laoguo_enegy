package com.unicom.iotdatahandleservice.application.utils;

import cn.hutool.json.JSONUtil;
import com.unicom.iotdatahandleservice.domain.model.dataformat.BoolDataFormat;
import com.unicom.iotdatahandleservice.domain.model.dataformat.DataFormat;
import com.unicom.iotdatahandleservice.domain.model.device.EventUnit;
import com.unicom.iotdatahandleservice.domain.model.device.PropUnit;
import com.unicom.iotdatahandleservice.domain.model.message.MsgEventUnit;
import com.unicom.iotdatahandleservice.domain.model.message.MsgItemUnit;
import com.unicom.iotdatahandleservice.domain.model.message.MsgPropUnit;
import com.unicom.iotdatahandleservice.domain.model.storage.DevRecordUnit;
import com.unicom.iotdatahandleservice.infrastructure.tsdb.entity.TSDBRecordEntity;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 属性存储处理
 *
 * @author GuoHuixu
 */

@Setter
@Component
public class DataStorageProcess {

    /**
     * 属性（设备）存储值处理
     * @param devRecordUnit 设备数据条目单元
     * @param propUnit 属性单元
     * @param msgPropUnit 上报消息属性单元
     */
    public void storeValueProcess(@NotNull DevRecordUnit devRecordUnit, @NotNull PropUnit propUnit, @NotNull MsgPropUnit msgPropUnit) {
        Map<Long, TSDBRecordEntity> varRecordEntityMap = devRecordUnit.getPropRecordEntityMap();
        TSDBRecordEntity tsdbRecordEntity;
        long timeStamp = msgPropUnit.getTimestamp();
        if (varRecordEntityMap.containsKey(timeStamp)) {
            tsdbRecordEntity = varRecordEntityMap.get(timeStamp);
        } else {
            tsdbRecordEntity = new TSDBRecordEntity(devRecordUnit.getPropNum());
            varRecordEntityMap.put(timeStamp, tsdbRecordEntity);
        }
        tsdbRecordEntity.setTimestamp(timeStamp);
        tsdbRecordEntity.getVarValues()[propUnit.getIndex()] = dataConvert(msgPropUnit.getCurrentValue(), propUnit.getPropConfigData().getDataFormat());
        tsdbRecordEntity.getVarValueOKs()[propUnit.getIndex()] = true;
    }

    /**
     * 属性（手动）存储值处理
     * @param devRecordUnit 设备数据条目单元
     * @param propUnit 属性单元
     */
    public void storeValueProcess(@NotNull DevRecordUnit devRecordUnit, @NotNull PropUnit propUnit) {
        Map<Long, TSDBRecordEntity> propRecordEntityMap = devRecordUnit.getPropRecordEntityMap();
        TSDBRecordEntity tsdbRecordEntity;
        long timeStamp = propUnit.getTimestamp();
        if (propRecordEntityMap.containsKey(timeStamp)) {
            tsdbRecordEntity = propRecordEntityMap.get(timeStamp);
        } else {
            tsdbRecordEntity = new TSDBRecordEntity(devRecordUnit.getPropNum());
            propRecordEntityMap.put(timeStamp, tsdbRecordEntity);
        }
        tsdbRecordEntity.setTimestamp(timeStamp);
        Object obj = dataConvert(propUnit.getCurrentValue(), propUnit.getPropConfigData().getDataFormat());
        tsdbRecordEntity.getVarValues()[propUnit.getIndex()] = obj;
        tsdbRecordEntity.getVarValueOKs()[propUnit.getIndex()] = true;
    }

    /**
     * 属性（手动）存储值处理
     * @param devRecordUnit 设备数据条目单元
     * @param propUnit 属性单元
     */
    public void storeHistoryValueProcess(@NotNull DevRecordUnit devRecordUnit, @NotNull PropUnit propUnit) {
        Map<Long, TSDBRecordEntity> propRecordEntityMap = devRecordUnit.getPropRecordEntityMap();
        TSDBRecordEntity tsdbRecordEntity;
        long timeStamp = propUnit.getHistoryTimeStamp();
        if (propRecordEntityMap.containsKey(timeStamp)) {
            tsdbRecordEntity = propRecordEntityMap.get(timeStamp);
        } else {
            tsdbRecordEntity = new TSDBRecordEntity(devRecordUnit.getPropNum());
            propRecordEntityMap.put(timeStamp, tsdbRecordEntity);
        }
        tsdbRecordEntity.setTimestamp(timeStamp);
        tsdbRecordEntity.getVarValues()[propUnit.getIndex()] = dataConvert(propUnit.getHistoryValue(), propUnit.getPropConfigData().getDataFormat());
        tsdbRecordEntity.getVarValueOKs()[propUnit.getIndex()] = true;
    }

    private Object dataConvert(Object data, @NotNull DataFormat dataFormat) {
        Object result = null;
        if (data != null) {
            switch (dataFormat.getDataType()) {
                case BOOL -> result = data.toString().equals(((BoolDataFormat) dataFormat).getTrueValue()) ? Boolean.TRUE : Boolean.FALSE;
                case INT, LONG, FLOAT, DOUBLE, TEXT -> result = data;
                case ARRAY, OBJECT -> result = JSONUtil.toJsonStr(data);
            }
        }
        return result;
    }

    /**
     * 事件存储值处理
     * @param devRecordUnit 设备数据条目单元
     * @param eventUnit 事件单元
     * @param msgEventUnit 上报事件属性单元
     */
    public void storeValueProcess(@NotNull DevRecordUnit devRecordUnit, @NotNull EventUnit eventUnit, @NotNull MsgEventUnit msgEventUnit) {

        Map<Long, TSDBRecordEntity> varRecordEntityMap = devRecordUnit.getEventRecordEntityMap();
        TSDBRecordEntity tsdbRecordEntity;
        long timeStamp = msgEventUnit.getTimestamp();
        if (varRecordEntityMap.containsKey(timeStamp)) {
            tsdbRecordEntity = varRecordEntityMap.get(timeStamp);
        } else {
            tsdbRecordEntity = new TSDBRecordEntity(devRecordUnit.getPropNum());
            varRecordEntityMap.put(timeStamp, tsdbRecordEntity);
        }
        tsdbRecordEntity.setTimestamp(timeStamp);
        Map<String, Object> storeValue = new HashMap<>();
        eventUnit.getItemMap().forEach(((itemLabel, itemUnit) -> {
            MsgItemUnit msgItemUnit = itemUnit.getMsgItemUnit();
            if (msgItemUnit != null) {
                storeValue.put(itemLabel, msgItemUnit.getCurrentValue());
            }
        }));
        tsdbRecordEntity.getVarValues()[eventUnit.getIndex()] = JSONUtil.toJsonStr(storeValue);
        boolean[] varValueOKs = tsdbRecordEntity.getVarValueOKs();
        varValueOKs[eventUnit.getIndex()] = true;
    }

    /**
     * 事件存储值处理
     * @param eventUnit 属性单元
     */
    public void storeValueProcess(@NotNull DevRecordUnit devRecordUnit, @NotNull EventUnit eventUnit) {

        Map<Long, TSDBRecordEntity> varRecordEntityMap = devRecordUnit.getEventRecordEntityMap();
        TSDBRecordEntity tsdbRecordEntity;
        long timeStamp = eventUnit.getTimestamp();
        if (varRecordEntityMap.containsKey(timeStamp)) {
            tsdbRecordEntity = varRecordEntityMap.get(timeStamp);
        } else {
            tsdbRecordEntity = new TSDBRecordEntity(devRecordUnit.getPropNum());
            varRecordEntityMap.put(timeStamp, tsdbRecordEntity);
        }
        tsdbRecordEntity.setTimestamp(timeStamp);
        Map<String, Object> storeValue = new HashMap<>();
        eventUnit.getItemMap().forEach(((itemLabel, itemUnit) -> storeValue.put(itemLabel, itemUnit.getCurrentValue())));
        tsdbRecordEntity.getVarValues()[eventUnit.getIndex()] = JSONUtil.toJsonStr(storeValue);
        boolean[] varValueOKs = tsdbRecordEntity.getVarValueOKs();
        varValueOKs[eventUnit.getIndex()] = true;
    }

    /**
     * 事件存储值处理
     * @param eventUnit 属性单元
     */
    public void storeHistoryValueProcess(@NotNull DevRecordUnit devRecordUnit, @NotNull EventUnit eventUnit) {

        Map<Long, TSDBRecordEntity> varRecordEntityMap = devRecordUnit.getEventRecordEntityMap();
        TSDBRecordEntity tsdbRecordEntity;
        long timeStamp = eventUnit.getHistoryTimeStamp();
        if (varRecordEntityMap.containsKey(timeStamp)) {
            tsdbRecordEntity = varRecordEntityMap.get(timeStamp);
        } else {
            tsdbRecordEntity = new TSDBRecordEntity(devRecordUnit.getPropNum());
            varRecordEntityMap.put(timeStamp, tsdbRecordEntity);
        }
        tsdbRecordEntity.setTimestamp(timeStamp);
        Map<String, Object> storeValue = new HashMap<>();
        eventUnit.getItemMap().forEach(((itemLabel, itemUnit) -> storeValue.put(itemLabel, itemUnit.getHistoryValue())));
        tsdbRecordEntity.getVarValues()[eventUnit.getIndex()] = JSONUtil.toJsonStr(storeValue);
        boolean[] varValueOKs = tsdbRecordEntity.getVarValueOKs();
        varValueOKs[eventUnit.getIndex()] = true;
    }
}