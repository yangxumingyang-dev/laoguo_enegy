package com.unicom.iotdatahandleservice.infrastructure.tsdb.entity;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * 数据片存储实体类
 *
 * @author GuoHuixu
 */
@Getter
@Setter
public class TSDBDevBatchEntity {

    /** 设备标识 */
    private String devLabel;

    /** 设备属性存储数据条目列表 */
    private List<TSDBRecordEntity> propRecordEntities = new ArrayList<>();

    /** 设备事件存储数据条目列表 */
    private List<TSDBRecordEntity> eventRecordEntities = new ArrayList<>();

    public TSDBDevBatchEntity(String devLabel) {
        this.devLabel = devLabel;
    }
}
