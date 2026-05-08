package com.unicom.iotdatahandleservice.enums;

import lombok.Getter;

/**
 * 运行状态枚举类
 */
@Getter
public enum RunningStatusEnum {

    ONLINE(1,"ONLINE"),
    OFFLINE(2,"OFFLINE");


    private int code;
    private String message;

    RunningStatusEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }

}
