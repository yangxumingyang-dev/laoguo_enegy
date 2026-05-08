package com.unicom.iotdatahandleservice.domain.model.storage;

import com.unicom.iotdatahandleservice.infrastructure.tsdb.entity.TSDBRecordEntity;
import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

/**
 * 设备数据条目单元
 *
 * @author GuoHuixu
 */
@Getter
@Setter
public class DevRecordUnit {

    /** 设备标识 */
    private String devLabel;

    /** 属性数目 */
    private int propNum;

    /** 事件数目 */
    private int eventNum;

    /** 时序数据库属性存储条目 */
    private Map<Long, TSDBRecordEntity> propRecordEntityMap = new HashMap<>();

    /** 时序数据库事件存储条目 */
    private Map<Long, TSDBRecordEntity> eventRecordEntityMap = new HashMap<>();

    public DevRecordUnit(String devLabel, int propNum, int eventNum) {

        this.devLabel = devLabel;
        this.propNum = propNum;
        this.eventNum = eventNum;
    }
}
