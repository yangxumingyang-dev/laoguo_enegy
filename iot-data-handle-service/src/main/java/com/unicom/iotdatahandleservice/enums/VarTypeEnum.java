package com.unicom.iotdatahandleservice.enums;

import lombok.Getter;

/**
 * 变量类型枚举类
 */
@Getter
public enum VarTypeEnum {

    PROPERTY(1,"PROPERTY"),
    EVENT(2,"EVENT");


    private int code;
    private String message;

    VarTypeEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }

}
