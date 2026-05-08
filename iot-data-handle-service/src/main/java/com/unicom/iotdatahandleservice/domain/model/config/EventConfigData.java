package com.unicom.iotdatahandleservice.domain.model.config;

import com.unicom.iotdatahandleservice.enums.DataStorageModeEnum;
import lombok.Getter;
import lombok.Setter;

/**
 * 事件设置数据
 *
 * @author GuoHuixu
 */
@Getter
@Setter
public class EventConfigData {

    /** 事件标识 */
    private String eventLabel;

    /** 存储识别码，共八位（64进制）：4~7位为设备号，3位为E，0~2位为变量号 */
    private String ShortId;

    /** 存储模式 */
    private DataStorageModeEnum storageMode;

}
