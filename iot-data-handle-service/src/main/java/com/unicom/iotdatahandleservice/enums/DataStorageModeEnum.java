package com.unicom.iotdatahandleservice.enums;

import lombok.Getter;

/**
 * 数据存储模式枚举类
 */
@Getter
public enum DataStorageModeEnum {

    NO_STORAGE(1,"NO_STORAGE"),
    CONTINUOUS(2,"CONTINUOUS"),
    METABOLIC(3,"METABOLIC");


    private int code;
    private String message;

    DataStorageModeEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }

}
