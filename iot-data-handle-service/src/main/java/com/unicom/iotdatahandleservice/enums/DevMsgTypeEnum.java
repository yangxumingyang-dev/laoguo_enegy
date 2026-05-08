package com.unicom.iotdatahandleservice.enums;

import lombok.Getter;

/**
 * 设备消息类型枚举类
 */
@Getter
public enum DevMsgTypeEnum {

    PROPERTY_REPORT(1, "PROPERTY_REPORT"),
    EVENT_REPORT(2, "EVENT_REPORT"),
    PROPERTY_SET(3, "PROPERTY_SET"),
    PROPERTY_SET_REPLY(4, "PROPERTY_SET_REPLY"),
    BATCH_REPORT(5, "BATCH_REPORT"),
    HISTORY_REPORT(6, "HISTORY_REPORT"),

    METHOD_INVOKE(7, "METHOD_INVOKE"),

    STATUS_REPORT(8, "STATUS_REPORT"),

    DEVICE_CONFIG(10, "DEVICE_CONFIG"),
    DEVICE_CONFIG_TIMEOUT_CHECK(11, "DEVICE_CONFIG_TIMEOUT_CHECK"),
    PROPERTY_SET_TIMEOUT_CHECK(13, "PROPERTY_SET_TIMEOUT_CHECK");

    private int code;
    private String message;

    DevMsgTypeEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }

}
