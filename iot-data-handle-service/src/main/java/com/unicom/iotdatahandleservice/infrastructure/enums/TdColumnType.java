package com.unicom.iotdatahandleservice.infrastructure.enums;

import lombok.Getter;

/**
 * TDengine支持的字段类型枚举
 * 运行时动态建表、修改表结构 统一使用
 */
@Getter
public enum TdColumnType {

    TIMESTAMP("TIMESTAMP"),
    BOOL("BOOL"),
    INT("INT"),
    LONG("BIGINT"),
    FLOAT("FLOAT"),
    DOUBLE("DOUBLE"),

    VARCHAR_32("VARCHAR(32)"),
    VARCHAR_64("VARCHAR(64)"),
    VARCHAR_255("VARCHAR(255)");

    private final String type;

    TdColumnType(String type) {
        this.type = type;
    }
}
