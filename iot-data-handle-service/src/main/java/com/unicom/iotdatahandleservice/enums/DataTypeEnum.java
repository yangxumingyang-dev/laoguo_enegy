package com.unicom.iotdatahandleservice.enums;

import lombok.Getter;

/**
 * 数据格式枚举类
 */
@Getter
public enum DataTypeEnum {

    BOOL(1,"boolean"),
    INT(2,"int"),
    LONG(3,"long"),
    FLOAT(4,"float"),
    DOUBLE(5,"double"),
    TEXT(6,"string"),
    PICTURE(11,"picture"),
    ARRAY(21,"array"),
    OBJECT(22,"object");


    private int code;
    private String message;

    DataTypeEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }

}
