package com.unicom.iotdatahandleservice.domain.service;

import com.unicom.iotdatahandleservice.domain.model.device.DevEntity;
import com.unicom.iotdatahandleservice.infrastructure.tsdb.service.ITdEngineService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * 时序数据库设备变量工厂类
 *
 * @author GuoHuixu
 */
@Component
public class TSDBDevVarFactory {

    @Resource
    private ITdEngineService tdEngineService;

    public void put(DevEntity devEntity) {
        tdEngineService.createStableIfNotExists(devEntity);
        tdEngineService.createSubTableIfNotExists(devEntity);
    }
}
