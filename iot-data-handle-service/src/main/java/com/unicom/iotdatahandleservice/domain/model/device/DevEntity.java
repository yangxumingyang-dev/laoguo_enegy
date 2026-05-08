package com.unicom.iotdatahandleservice.domain.model.device;

import com.unicom.iotdatahandleservice.domain.model.message.PropSetMsg;
import lombok.Getter;
import lombok.Setter;

import java.util.*;

/**
 * 设备处理实体类
 *
 * @author GuoHuixu
 */
@Getter
@Setter
public class DevEntity {

    /** 物模型名称 */
    private String thingModelName;

    /** 设备标识 */
    private String devLabel;

    /** 属性字典 */
    private Map<String, PropUnit> propMap = new LinkedHashMap<>();

    /** 事件字典 */
    private Map<String, EventUnit> eventMap = new LinkedHashMap<>();

    /** 运行状态 */
    private PropUnit runningStatus;

    /** 设备属性设置（进行中）信息 */
    private PropSetMsg propSetMsg;

}
