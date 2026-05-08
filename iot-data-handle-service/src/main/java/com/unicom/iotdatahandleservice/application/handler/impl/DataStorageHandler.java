package com.unicom.iotdatahandleservice.application.handler.impl;

import com.unicom.iotdatahandleservice.application.entity.GlobalDataEntity;
import com.unicom.iotdatahandleservice.domain.constant.DataStorageParams;
import com.unicom.iotdatahandleservice.domain.model.storage.DevRecordUnit;
import com.unicom.iotdatahandleservice.infrastructure.tsdb.entity.TSDBDevBatchEntity;
import com.unicom.iotdatahandleservice.infrastructure.tsdb.service.ITdEngineService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 数据存储处理类
 *
 * @author GuoHuixu
 */
@Slf4j
@Component
public class DataStorageHandler {

    @Resource
    private GlobalDataEntity globalDataEntity;

    @Resource
    private ITdEngineService tdEngineService;

    public synchronized int getRecordNum() {
        int recordNum = 0;
        for(Map.Entry<String, TSDBDevBatchEntity> entry: globalDataEntity.getTsdbDevBatchEntityMap().entrySet()) {
            recordNum += entry.getValue().getPropRecordEntities().size() + entry.getValue().getEventRecordEntities().size();
        }
        return recordNum;
    }

    public synchronized void insertList(@NotNull DevRecordUnit devRecordUnit) {

        Map<String, TSDBDevBatchEntity> tsdbTabletEntityMap = globalDataEntity.getTsdbDevBatchEntityMap();
        String devLabel = devRecordUnit.getDevLabel();
        TSDBDevBatchEntity tsdbDevBatchEntity;
        boolean isNotContained = false;
        if (tsdbTabletEntityMap.containsKey(devLabel)) {
            tsdbDevBatchEntity = tsdbTabletEntityMap.get(devLabel);
        } else {
            tsdbDevBatchEntity = new TSDBDevBatchEntity(devLabel);
            isNotContained = true;
        }

        devRecordUnit.getPropRecordEntityMap().forEach((timeStamp, tsdbRecordEntity) -> {
            int varRecordValueNum = tsdbRecordEntity.getVarValues().length;
            if (varRecordValueNum > 0) {
                tsdbDevBatchEntity.getPropRecordEntities().add(tsdbRecordEntity);
            }
        });
        devRecordUnit.getEventRecordEntityMap().forEach((timeStamp, tsdbRecordEntity) -> {
            int varRecordValueNum = tsdbRecordEntity.getVarValues().length;
            if (varRecordValueNum > 0) {
                tsdbDevBatchEntity.getEventRecordEntities().add(tsdbRecordEntity);
            }
        });

        if (isNotContained && !tsdbDevBatchEntity.getPropRecordEntities().isEmpty()) {
            tsdbTabletEntityMap.put(devLabel, tsdbDevBatchEntity);
        }
    }

    public void saveList(@NotNull Map<String, TSDBDevBatchEntity> tsdbDevBatchEntityMap) {
        tdEngineService.batchInsert(tsdbDevBatchEntityMap);
    }
}
