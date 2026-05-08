package com.unicom.iotdatahandleservice.domain.service;

import com.unicom.iotdatahandleservice.application.entity.GlobalDataEntity;
import com.unicom.iotdatahandleservice.domain.model.config.*;
import com.unicom.iotdatahandleservice.domain.model.device.DevEntity;
import com.unicom.iotdatahandleservice.domain.model.device.EventUnit;
import com.unicom.iotdatahandleservice.domain.model.device.ItemUnit;
import com.unicom.iotdatahandleservice.domain.model.device.PropUnit;
import com.unicom.iotdatahandleservice.enums.VarTypeEnum;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

/**
 * 设备处理工厂类
 *
 * @author GuoHuixu
 */
@Slf4j
@Component
public class DevEntityFactory {

    @Resource
    private GlobalDataEntity globalDataEntity;

    /**
     * 根据设备配置添加或更新设备处理实体
     * @param devConfig 设备配置
     */
    public DevEntity put(@NotNull DevConfig devConfig) {

        DevEntity devEntity = this.newDevEntity(devConfig);
        globalDataEntity.getDevEntityMap().put(devConfig.getDevLabel(), devEntity);
        return devEntity;
    }

    /**
     * 创建设备实体
     * @param devConfig 设备配置
     * @return 设备实体
     */
    private @NotNull DevEntity newDevEntity(@NotNull DevConfig devConfig) {

        DevEntity devEntity = new DevEntity();
        devEntity.setDevLabel(devConfig.getDevLabel());
        devEntity.setThingModelName(devConfig.getThingModelName());

        int i = 0;
        for (PropConfigData propConfigData : devConfig.getPropConfigData()) {
            String propLabel = propConfigData.getPropLabel();
            PropUnit propUnit = new PropUnit();
            propUnit.setIndex(i++);
            propUnit.setVarType(VarTypeEnum.PROPERTY);
            propUnit.setPropConfigData(propConfigData);
            devEntity.getPropMap().put(propLabel, propUnit);
            if (propLabel.equals("runningStatus")) {
                devEntity.setRunningStatus(propUnit);
            }
        }

        i = 0;
        for (EventConfig eventConfig : devConfig.getEventConfigs()) {
            String eventLabel = eventConfig.getEventConfigData().getEventLabel();
            EventUnit eventUnit = new EventUnit();
            eventUnit.setIndex(i++);
            eventUnit.setEventConfigData(eventConfig.getEventConfigData());
            eventConfig.getItemConfigData().forEach(itemConfigData -> {
                String itemLabel = itemConfigData.getItemLabel();
                ItemUnit itemUnit = new ItemUnit();
                itemUnit.setVarType(VarTypeEnum.EVENT);
                itemUnit.setItemConfigData(itemConfigData);
                eventUnit.getItemMap().put(itemLabel, itemUnit);
            });
            devEntity.getEventMap().put(eventLabel, eventUnit);
        }
        return devEntity;
    }

    /**
     * 根据设备标识移除设备处理实体
     * @param deviceLabel 设备标识
     */
    public void remove(String deviceLabel) {
        globalDataEntity.getDevEntityMap().remove(deviceLabel);
    }
}
