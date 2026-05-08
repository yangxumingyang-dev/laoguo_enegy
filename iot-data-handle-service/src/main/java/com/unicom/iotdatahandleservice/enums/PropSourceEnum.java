package com.unicom.iotdatahandleservice.enums;

import lombok.Getter;

/**
 * 属性来源枚举类
 */
@Getter
public enum PropSourceEnum {

    DEVICE(1,"DEVICE"),
    MANUAL(2,"MANUAL");


    private int code;
    private String message;

    PropSourceEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }

}
