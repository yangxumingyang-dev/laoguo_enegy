package com.unicom.iotdatahandleservice.application.entity;

import com.unicom.iotdatahandleservice.domain.model.device.DevEntity;
import com.unicom.iotdatahandleservice.domain.model.message.DevConfigCmd;
import com.unicom.iotdatahandleservice.domain.model.message.DevMsg;
import com.unicom.iotdatahandleservice.infrastructure.tsdb.entity.TSDBDevBatchEntity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * 全局待处理数据队列实体类
 *
 * @author GuoHuixu
 */
@Getter
@Setter
@NoArgsConstructor
@Component
public class GlobalDataEntity {

    /** 设备实体字典 */
    private HashMap<String, DevEntity> devEntityMap = new HashMap<>();

    /** 设备设置命令 */
    private DevConfigCmd devConfigCmd;

    /** 属性设置队列 */
    private Queue<DevMsg> sysCmdMsgs = new ConcurrentLinkedQueue<>();

    /** 实时消息处理队列 */
    private Queue<DevMsg> realtimeReportMsgs = new ConcurrentLinkedQueue<>();

    /** 历史消息处理队列 */
    private Queue<DevMsg> historyReportMsgs = new ConcurrentLinkedQueue<>();

    /** 数据片存储字典 */
    private Map<String, TSDBDevBatchEntity> tsdbDevBatchEntityMap = new LinkedHashMap<>();

}
