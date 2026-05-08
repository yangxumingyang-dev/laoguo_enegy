package com.unicom.iotdatahandleservice.starter.runner;

import cn.hutool.cron.CronUtil;
import cn.hutool.cron.task.Task;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;
import com.unicom.iotdatahandleservice.application.entity.GlobalDataEntity;
import com.unicom.iotdatahandleservice.application.handler.MainCycle;
import com.unicom.iotdatahandleservice.domain.model.config.*;
import com.unicom.iotdatahandleservice.domain.model.dataformat.*;
import com.unicom.iotdatahandleservice.domain.model.message.DevConfigCmd;
import com.unicom.iotdatahandleservice.domain.model.message.MsgEventUnit;
import com.unicom.iotdatahandleservice.domain.model.message.MsgPropUnit;
import com.unicom.iotdatahandleservice.domain.model.message.RealtimeReportMsg;
import com.unicom.iotdatahandleservice.enums.DataStorageModeEnum;
import com.unicom.iotdatahandleservice.enums.DevMsgTypeEnum;
import com.unicom.iotdatahandleservice.enums.PropSourceEnum;
import com.unicom.iotdatahandleservice.performance.listener.DevConfigListener;
import com.unicom.iotdatahandleservice.performance.listener.PropSetMsgListener;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;

/**
 * 主循环
 *
 * @author GuoHuixu
 */
@Component
public class RunnerTest {

    @Resource
    private GlobalDataEntity globalDataEntity;

    @Resource
    private MainCycle mainCycle;

    private int exeTimes = 0;

    @Resource
    PropSetMsgListener propSetMsgListener;

    @Resource
    DevConfigListener devConfigListener;

    int DevNum = 1000;

    int RealtimeMsgNum = 2000;

    int recordsNum = 0;

    public void runTest() throws InterruptedException {

        DevConfigCmd devConfigCmd = new DevConfigCmd();

        for (int i = 0; i < DevNum; i++) {
            DevConfig devConfig = new DevConfig();
            devConfig.setThingModelName("A");
            devConfig.setPropConfigData(new LinkedList<>());
            devConfig.setEventConfigs(new ArrayList<>());
            String deviceLabel = "A" + i;
            devConfig.setDevLabel(deviceLabel);

            PropConfigData statusConfigData = new PropConfigData();
            String statusLabel = "runningStatus";
            statusConfigData.setPropLabel(statusLabel);
            statusConfigData.setShortId(deviceLabel + statusLabel);
            statusConfigData.setPropSource(PropSourceEnum.DEVICE);
            statusConfigData.setStorageMode(DataStorageModeEnum.CONTINUOUS);
            TextDataFormat statusDataFormat = new TextDataFormat();
            statusConfigData.setDataFormat(statusDataFormat);
            devConfig.getPropConfigData().add(statusConfigData);
            for (int j = 0; j < 102; j++) {
                PropConfigData propConfigData = new PropConfigData();
                String propLabel = "a" + j;
                propConfigData.setPropLabel(propLabel);
                propConfigData.setShortId(deviceLabel + propLabel);
                propConfigData.setPropSource(PropSourceEnum.DEVICE);
                propConfigData.setStorageMode(DataStorageModeEnum.CONTINUOUS);
                if (j < 20) {
                    BoolDataFormat dataFormat = new BoolDataFormat();
                    dataFormat.setTrueValue("true");
                    dataFormat.setFalseValue("false");
                    propConfigData.setDataFormat(dataFormat);
                } else if (j < 40) {
                    IntDataFormat dataFormat = new IntDataFormat();
                    propConfigData.setDataFormat(dataFormat);
                } else if (j < 60) {
                    LongDataFormat dataFormat = new LongDataFormat();
                    propConfigData.setDataFormat(dataFormat);
                } else if (j < 80) {
                    FloatDataFormat dataFormat = new FloatDataFormat();
                    propConfigData.setDataFormat(dataFormat);
                    dataFormat.setDecimalDigits(3);
                } else if (j < 100) {
                    DoubleDataFormat dataFormat = new DoubleDataFormat();
                    dataFormat.setDecimalDigits(3);
                    propConfigData.setDataFormat(dataFormat);
                } else if (j == 100) {
                    ArrayDataFormat arrayDataFormat = new ArrayDataFormat();
                    DoubleDataFormat doubleDataFormat = new DoubleDataFormat();
                    doubleDataFormat.setDecimalDigits(2);
                    arrayDataFormat.setSubDataFormat(doubleDataFormat);
                    propConfigData.setDataFormat(arrayDataFormat);
                } else {
                    ObjectDataFormat objectDataFormat = new ObjectDataFormat();
                    DoubleDataFormat doubleDataFormat1 = new DoubleDataFormat();
                    doubleDataFormat1.setDecimalDigits(2);
                    objectDataFormat.getDataFormatMap().put("s0", doubleDataFormat1);
                    DoubleDataFormat doubleDataFormat2 = new DoubleDataFormat();
                    doubleDataFormat2.setDecimalDigits(2);
                    propConfigData.setDataFormat(objectDataFormat);
                    objectDataFormat.getDataFormatMap().put("s1", doubleDataFormat2);
                }
                devConfig.getPropConfigData().add(propConfigData);
            }
            for (int j = 0; j < 10; j++) {
                EventConfig eventConfig = new EventConfig();
                EventConfigData eventConfigData = new EventConfigData();
                String eventLabel = "h" + j;
                eventConfigData.setEventLabel(eventLabel);
                eventConfigData.setShortId(deviceLabel + eventLabel);
                eventConfigData.setStorageMode(DataStorageModeEnum.CONTINUOUS);
                eventConfig.setEventConfigData(eventConfigData);
                eventConfig.setItemConfigData(new ArrayList<>());
                for (int k = 0; k < 100; k++) {
                    ItemConfigData itemConfigData = new ItemConfigData();
                    String itemLabel = "p" + k;
                    itemConfigData.setItemLabel(itemLabel);
                    DoubleDataFormat dataFormat = new DoubleDataFormat();
                    dataFormat.setDecimalDigits(2);
                    itemConfigData.setDataFormat(dataFormat);
                    eventConfig.getItemConfigData().add(itemConfigData);
                }
                devConfig.getEventConfigs().add(eventConfig);
            }
            //String jsonStr = JSONUtil.toJsonStr(devConfig);
            //DevConfig devConfig1 = JSONUtil.toBean(jsonStr, DevConfig.class);
            devConfigCmd.getPutDevConfigs().add(devConfig);
        }
        for (int i = 0; i < 4; i++) {
            DevConfig devConfig = new DevConfig();
            devConfig.setThingModelName("B");
            devConfig.setPropConfigData(new LinkedList<>());
            devConfig.setEventConfigs(new ArrayList<>());
            String deviceLabel = "B" + i;
            devConfig.setDevLabel(deviceLabel);

            PropConfigData statusConfigData = new PropConfigData();
            String statusLabel = "runningStatus";
            statusConfigData.setPropLabel(statusLabel);
            statusConfigData.setShortId(deviceLabel + statusLabel);
            statusConfigData.setPropSource(PropSourceEnum.DEVICE);
            statusConfigData.setStorageMode(DataStorageModeEnum.CONTINUOUS);
            TextDataFormat statusDataFormat = new TextDataFormat();
            statusConfigData.setDataFormat(statusDataFormat);
            devConfig.getPropConfigData().add(statusConfigData);
            for (int j = 0; j < 4; j++) {
                PropConfigData propConfigData = new PropConfigData();
                String propLabel = "b" + j;
                propConfigData.setPropLabel(propLabel);
                propConfigData.setShortId(deviceLabel + propLabel);
                propConfigData.setPropSource(PropSourceEnum.DEVICE);
                propConfigData.setStorageMode(DataStorageModeEnum.CONTINUOUS);
                ArrayDataFormat arrayDataFormat = new ArrayDataFormat();
                DoubleDataFormat doubleDataFormat = new DoubleDataFormat();
                doubleDataFormat.setDecimalDigits(2);
                arrayDataFormat.setSubDataFormat(doubleDataFormat);
                propConfigData.setDataFormat(arrayDataFormat);
                devConfig.getPropConfigData().add(propConfigData);
            }
            //String jsonStr = JSONUtil.toJsonStr(devConfig);
            //System.out.println(jsonStr);
            devConfigCmd.getPutDevConfigs().add(devConfig);
        }
        devConfigListener.devConfigMsgGenerate(devConfigCmd);

        /*DeviceLogProdmqtt deviceLogProdmqtt = new DeviceLogProdmqtt();
        deviceLogProdmqtt.setId("ABCDS");
        deviceLogProdmqtt.setTimestamp(new Timestamp(System.currentTimeMillis()));
        deviceLogProdmqtt.setDeviceLabel("A0");
        int a = deviceLogProdmqttMapper.insert(deviceLogProdmqtt);
        System.out.println(a);
        this.service.save(deviceLogProdmqtt);*/

        CronUtil.schedule("*/1 * * * * ?", (Task)() -> {
            if (exeTimes > -1) {
                if (recordsNum < 1000000) {
                    realtimeNormalGenerated();
                }
                //realtimeArrayGenerated();
                exeTimes++;
            }
            /*System.out.printf("++++++++++++++" + new SimpleDateFormat("HH:mm:ss:SSS").format(new Date()) +
                    String.format("  RealtimeReportMsgNum: %d", globalDataEntity.getRealtimeReportMsgs().size()) + "++++++++++++++%n");*/
        });
        //realtimeNormalGenerated();
        mainCycle.runCycle();
        propSetMsgListener.propSetCmdListen();
        Thread.sleep(1000);
        //数据下发测试
        /*PropSetReplyMsg propSetReplyMsg = new PropSetReplyMsg();
        propSetReplyMsg.setDevMsgType(DevMsgTypeEnum.PROPERTY_SET_REPLY);
        propSetReplyMsg.setDeviceLabel("A0");
        propSetReplyMsg.setResult("success");
        propSetReplyMsg.setMessageId("2");
        globalDataEntity.getSysCmdMsgs().add(propSetReplyMsg);*/
        Thread.sleep(1000);
        //设备设置测试
        /*devConfigCmd = new DevConfigCmd();
        devConfigCmd.getRemoveDevLabels().add("A0");
        for (int i=2; i<4; i++) {
            DevConfig devConfig = new DevConfig();
            devConfig.setPropConfigData(new LinkedList<>());
            devConfig.setEventConfigs(new ArrayList<>());
            devConfig.setAlgoConfigs(new ArrayList<>());
            String deviceLabel = "A" + i;
            devConfig.setDevLabel(deviceLabel);
            for (int j=0; j<10; j++) {
                PropConfigData propConfigData = new PropConfigData();
                String propLabel = "a" + j;
                propConfigData.setPropLabel(propLabel);
                propConfigData.setShortId(deviceLabel + propLabel);
                propConfigData.setPropSource(PropSourceEnum.DEVICE);
                propConfigData.setStorageMode(DataStorageModeEnum.CONTINUOUS);
                DoubleDataFormat dataFormat = new DoubleDataFormat();
                dataFormat.setDecimalDigits(2);
                propConfigData.setDataFormat(dataFormat);
                devConfig.getPropConfigData().add(propConfigData);
            }
            devConfigCmd.getPutDevConfigs().add(devConfig);
        }
        devConfigListener.devConfigMsgGenerate(devConfigCmd);*/
        Thread.sleep(30000);
    }

    private void realtimeNormalGenerated() {

        long baseTimeStamp = System.currentTimeMillis();
        for (int i = 0; i < RealtimeMsgNum; i++) {
            RealtimeReportMsg realtimeReportMsg = new RealtimeReportMsg();
            realtimeReportMsg.setDevMsgType(DevMsgTypeEnum.BATCH_REPORT);
            realtimeReportMsg.setMsgTimeStamp(System.currentTimeMillis());
            realtimeReportMsg.setDeviceLabel("A" + i % DevNum);
            ArrayList<MsgPropUnit> msgPropUnits = new ArrayList<>();
            long timeStamp = baseTimeStamp + i / DevNum;
            for (int j = 0; j < 102; j++) {
                MsgPropUnit msgPropUnit = new MsgPropUnit();
                msgPropUnit.setPropLabel("a" + j);
                msgPropUnit.setTimestamp(timeStamp);
                if (j < 20) {
                    msgPropUnit.setCurrentValue("false");
                    /*if (j == 0) msgPropUnit.setCurrentValue("true");
                    if (j == 1) msgPropUnit.setCurrentValue("wrong");*/
                } else if (j < 40) {
                    msgPropUnit.setCurrentValue(j);
                } else if (j < 60) {
                    msgPropUnit.setCurrentValue(j);
                } else if (j < 80) {
                    msgPropUnit.setCurrentValue(((float)j)/1000);
                } else if (j < 100) {
                    msgPropUnit.setCurrentValue(((float)j)/1000);
                    //if (j == 80) msgPropUnit.setCurrentValue("0.67");
                } else if (j == 100) {
                    ArrayList<Double> list = new ArrayList<>();
                    list.add(0.4111d);
                    list.add(0.4211d);
                    list.add(0.4311d);
                    list.add(0.4411d);
                    list.add(0.4555d);
                    msgPropUnit.setCurrentValue(JSONUtil.toJsonStr(list));
                } else {
                    Map<String, Object> map = new HashMap<>();
                    map.put("s0", 0.3633d);
                    map.put("s1", 0.3755d);
                    //map.put("s2", 0.3855d);
                    msgPropUnit.setCurrentValue(JSONUtil.toJsonStr(map));
                }
                msgPropUnits.add(msgPropUnit);
            }
            MsgPropUnit msgPropUnit = new MsgPropUnit();
            msgPropUnit.setPropLabel("runningStatus");
            msgPropUnit.setTimestamp(timeStamp);
            msgPropUnit.setCurrentValue("ONLINE");
            msgPropUnits.add(msgPropUnit);

            ArrayList<MsgEventUnit> msgEventUnits = new ArrayList<>();
            /*for (int j=0; j<22; j++) {
                MsgEventUnit msgEventUnit = new MsgEventUnit();
                msgEventUnit.setEventLabel("h" + j);
                msgEventUnit.setTimestamp(System.currentTimeMillis());
                msgEventUnit.setMsgItemMap(new HashMap<>());
                for (int k=0; k<102; k++) {
                    MsgItemUnit msgItemUnit = new MsgItemUnit(String.valueOf(Math.random()));
                    //msgItemUnit.setVarType(VarTypeEnum.EVENT);
                    msgEventUnit.getMsgItemMap().put("p" + k, msgItemUnit);
                }
                msgEventUnits.add(msgEventUnit);
            }*/
            /*try {
                if(i%4 == 3) {
                    Thread.sleep(1L);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }*/
            realtimeReportMsg.setMsgPropUnits(msgPropUnits);
            realtimeReportMsg.setMsgEventUnits(msgEventUnits);
            globalDataEntity.getRealtimeReportMsgs().offer(realtimeReportMsg);
            recordsNum++;
        }
        //System.out.println("**********************Message send: " + recordsNum);
    }

    private void realtimeArrayGenerated() {

        for(int i=0; i<4; i++) {
            RealtimeReportMsg realtimeReportMsg = new RealtimeReportMsg();
            realtimeReportMsg.setDevMsgType(DevMsgTypeEnum.PROPERTY_REPORT);
            realtimeReportMsg.setMsgTimeStamp(System.currentTimeMillis());
            realtimeReportMsg.setDeviceLabel("B" + i % 4);
            ArrayList<MsgPropUnit> msgPropUnits = new ArrayList<>();
            for(int j=0; j<4; j++) {
                MsgPropUnit msgPropUnit = new MsgPropUnit();
                msgPropUnit.setPropLabel("b"+ j);
                msgPropUnit.setTimestamp(System.currentTimeMillis());
                JSONArray array = new JSONArray();
                for(int k=0; k<40000; k++) {
                    array.add(String.valueOf(Math.random()));
                }
                msgPropUnit.setCurrentValue(array.toString());
                msgPropUnits.add(msgPropUnit);
            }
            MsgPropUnit msgPropUnit = new MsgPropUnit();
            msgPropUnit.setPropLabel("runningStatus");
            msgPropUnit.setTimestamp(System.currentTimeMillis());
            msgPropUnit.setCurrentValue("ONLINE");
            msgPropUnits.add(msgPropUnit);
            /*try {
                if(i%4 == 3) {
                    Thread.sleep(1L);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }*/
            realtimeReportMsg.setMsgPropUnits(msgPropUnits);
            globalDataEntity.getRealtimeReportMsgs().offer(realtimeReportMsg);
        }
    }
}
