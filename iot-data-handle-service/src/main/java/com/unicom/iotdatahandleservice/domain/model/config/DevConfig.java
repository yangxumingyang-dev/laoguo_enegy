package com.unicom.iotdatahandleservice.domain.model.config;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 设备设置类
 *
 * @author GuoHuixu
 */
@Getter
@Setter
public class DevConfig {

    /** 物模型名称 */
    private String thingModelName;

    /** 设备标识 */
    private String devLabel;

    /** 属性设置 */
    private List<PropConfigData> propConfigData;

    /** 事件设置 */
    private List<EventConfig> eventConfigs;

}
