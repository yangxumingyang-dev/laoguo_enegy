package com.unicom.iotdatahandleservice.domain.model.config;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 事件设置类
 *
 * @author GuoHuixu
 */
@Getter
@Setter
public class EventConfig {

    /** 事件设置数据 */
    private EventConfigData eventConfigData;

    /** 数据项设置 */
    private List<ItemConfigData> itemConfigData;

}
