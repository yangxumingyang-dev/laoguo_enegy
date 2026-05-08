package com.unicom.iotdatahandleservice.infrastructure.tsdb.service;

import com.unicom.iotdatahandleservice.domain.model.device.DevEntity;
import com.unicom.iotdatahandleservice.infrastructure.tsdb.entity.TSDBDevBatchEntity;

import java.util.Map;

/**
 * TDengine核心操作服务
 * 包含：运行时动态建库、动态建超级表、动态建子表、动态修改表结构、高效批量写入
 */
public interface ITdEngineService {

    /**
     * 动态创建数据库 (不存在则创建)
     */
    //void createDatabaseIfNotExists();

    /**
     * 动态创建超级表 (不存在则创建)
     * @param devEntity 设备实体
     */
    void createStableIfNotExists(DevEntity devEntity);

    /**
     * 动态创建子表 (基于指定超级表，不存在则创建)
     * @param devEntity 设备实体
     */
    void createSubTableIfNotExists(DevEntity devEntity);

    /**
     * 动态修改表结构 → 给超级表新增字段，所有子表自动同步结构
     * @param devEntity 设备实体
     */
    //void updateStable(DevEntity devEntity);

    /**
     * 一站式高效批量写入 (核心推荐)
     * 流程：运行时自动建库 → 自动建超级表 → 自动建子表 → 分批次高效写入数据
     * @param tsdbDevBatchEntityMap 数据片存储字典
     * @return 写入成功条数
     */
    void batchInsert(Map<String, TSDBDevBatchEntity> tsdbDevBatchEntityMap);
}
