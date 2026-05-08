package com.unicom.iotdatahandleservice.application.handler;

import cn.hutool.core.util.StrUtil;
import cn.hutool.cron.CronUtil;
import cn.hutool.cron.task.Task;
import com.unicom.iotdatahandleservice.application.entity.GlobalDataEntity;
import com.unicom.iotdatahandleservice.application.handler.impl.DataStorageHandler;
import com.unicom.iotdatahandleservice.application.handler.impl.RealtimeMsgHandler;
import com.unicom.iotdatahandleservice.application.handler.impl.SysCmdMsgHandler;
import com.unicom.iotdatahandleservice.domain.constant.DataStorageParams;
import com.unicom.iotdatahandleservice.domain.model.device.DevEntity;
import com.unicom.iotdatahandleservice.domain.model.message.DevMsg;
import com.unicom.iotdatahandleservice.domain.model.storage.DevRecordUnit;
import com.unicom.iotdatahandleservice.infrastructure.tsdb.entity.TSDBDevBatchEntity;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 线程循环处理类
 *
 * @author GuoHuixu
 */
@Slf4j
@Component
public class MainCycle {

    @Resource
    private GlobalDataEntity globalDataEntity;

    @Resource
    private SysCmdMsgHandler sysCmdMsgHandler;

    @Resource
    private RealtimeMsgHandler realtimeMsgHandler;

    @Resource
    private DataStorageHandler dataStorageHandler;

    /** 属性设置队列 */
    private final Queue<DevMsg> sysCmdMsgs;

    /** 实时消息处理队列 */
    private final Queue<DevMsg> realtimeMsgs;

    public MainCycle(@NotNull GlobalDataEntity globalDataEntity) {
        sysCmdMsgs = globalDataEntity.getSysCmdMsgs();
        realtimeMsgs = globalDataEntity.getRealtimeReportMsgs();
    }

    /**
     * 线程处理循环
     */
    public void runCycle() {
        log.info("<MainCycle> Main cycle started!");
        Thread thread1 = new Thread(() -> {
            System.out.println("<MainCycle> Msg cycle started!");
            try {
                this.msgHandleCycle();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
        thread1.start();
        Thread thread2 = new Thread(() -> {
            System.out.println("<MainCycle> Storage cycle started!");
            try {
                this.storageHandleCycle();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
        thread2.start();
        CronUtil.schedule("*/1 * * * * ?", (Task)() -> {
            int msgNum = sysCmdMsgs.size() + realtimeMsgs.size();
            int recordNum = dataStorageHandler.getRecordNum();
            System.out.printf("--------------" + new SimpleDateFormat("HH:mm:ss:SSS").format(new Date()) +
                    String.format("  MsgNum: %d, RecordNum: %d", msgNum, recordNum) + "--------------%n");
        });
        CronUtil.setMatchSecond(true);
        CronUtil.start();
    }

    /**
     * 消息处理循环
     */
    public void msgHandleCycle() throws InterruptedException {
        while (true) {
            boolean pollExist = false;
            DevMsg sysCmdMsg = sysCmdMsgs.poll();
            while (sysCmdMsg != null) {
                pollExist = true;
                this.msgHandle(sysCmdMsg);
                sysCmdMsg = sysCmdMsgs.poll();
            }
            DevMsg realtimeMsg = realtimeMsgs.poll();
            while (realtimeMsg != null) {
                pollExist = true;
                this.msgHandle(realtimeMsg);
                realtimeMsg = realtimeMsgs.poll();
            }
            if (!pollExist) {
                Thread.sleep(20);
            }
        }
    }
    /**
     * 存储处理循环
     */
    public void storageHandleCycle() throws InterruptedException {

        Map<String, TSDBDevBatchEntity> tsdbDevBatchEntityMap;
        boolean saveEn = false, forceSave = false;
        while (true) {
            if (dataStorageHandler.getRecordNum() >= DataStorageParams.BATCH_SAVE_MUNBER || forceSave) {
                forceSave = false;
                saveEn = true;
            } else {
                forceSave = true;
                saveEn = false;
                Thread.sleep(100);
            }
            if (saveEn) {
                tsdbDevBatchEntityMap = new HashMap<>(globalDataEntity.getTsdbDevBatchEntityMap());
                globalDataEntity.getTsdbDevBatchEntityMap().clear();
                dataStorageHandler.saveList(tsdbDevBatchEntityMap);
            }
        }
    }

    /**
     * 消息处理方法
     */
    private void msgHandle(@NotNull DevMsg devMsg) {
        // 判断当前设备标识是否在设备处理实体群组中，不在舍弃。
        String deviceLabel = devMsg.getDeviceLabel();
        HashMap<String, DevEntity> deviceEntityMap = globalDataEntity.getDevEntityMap();
        if (StrUtil.isBlank(deviceLabel) || !deviceEntityMap.containsKey(deviceLabel)) {
            return;
        }
        DevEntity devEntity = deviceEntityMap.get(deviceLabel);
        //为消息实体添加设备关联关系。
        devMsg.setDevEntity(devEntity);
        DevRecordUnit devRecordUnit = new DevRecordUnit(deviceLabel, devEntity.getPropMap().size(), devEntity.getEventMap().size());
        switch (devMsg.getDevMsgType()) {
            case DEVICE_CONFIG, PROPERTY_SET, PROPERTY_SET_REPLY,
                 DEVICE_CONFIG_TIMEOUT_CHECK, PROPERTY_SET_TIMEOUT_CHECK -> sysCmdMsgHandler.handle(devMsg, devRecordUnit);
            case STATUS_REPORT, PROPERTY_REPORT, EVENT_REPORT, BATCH_REPORT -> realtimeMsgHandler.handle(devMsg, devRecordUnit);
        }
        //存储处理
        dataStorageHandler.insertList(devRecordUnit);
    }

}
