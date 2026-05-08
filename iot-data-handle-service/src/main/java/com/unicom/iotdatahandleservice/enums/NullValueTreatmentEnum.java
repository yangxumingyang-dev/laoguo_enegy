package com.unicom.iotdatahandleservice.enums;

import lombok.Getter;

/**
 * 空值处理方法枚举类
 */
@Getter
public enum NullValueTreatmentEnum {

    DISCARD(1,"DISCARD"),
    NORMAL_VALUE(2,"NORMAL_VALUE"),
    CURRENT_VALUE(3,"CURRENT_VALUE");


    private int code;
    private String message;

    NullValueTreatmentEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }

}
