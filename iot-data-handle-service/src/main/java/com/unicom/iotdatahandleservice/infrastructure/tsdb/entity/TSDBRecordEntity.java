package com.unicom.iotdatahandleservice.infrastructure.tsdb.entity;

import lombok.Getter;
import lombok.Setter;

/**
 * 时序数据库存储条目实体类
 *
 * @author GuoHuixu
 */
@Getter
@Setter
public class TSDBRecordEntity {

    /** 时间戳 */
    private long timestamp;

    /** 变量值数组 */
    private Object[] varValues;

    private boolean[] varValueOKs;

    public TSDBRecordEntity(int varValueNum) {
        varValues = new Object[varValueNum];
        varValueOKs = new boolean[varValueNum];
    }

}
