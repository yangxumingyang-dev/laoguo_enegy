package com.unicom.iotdatahandleservice.domain.constant;

/**
 * 消息处理参数
 *
 * @author GuoHuixu
 */
public interface DataStorageParams {

    /** 变化存储过滤时间，单位：ms */
    long METABOLIC_FILTERING_TIME = 1000L;

    /** 批量保存触发条数 */
    int BATCH_SAVE_MUNBER = 1000;

    String IOTDB_DATEBASE_NAME = "root.iot1";

    /** 是否允许多线程存储 */
    boolean MULTI_THREADS_EN = true;

    /** 是否允许存储路径含有特殊字符 */
    boolean SPECIAL_CHARACTER_EN = false;

}
