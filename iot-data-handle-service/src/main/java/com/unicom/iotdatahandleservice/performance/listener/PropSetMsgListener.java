package com.unicom.iotdatahandleservice.performance.listener;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.unicom.iotdatahandleservice.application.entity.GlobalDataEntity;
import com.unicom.iotdatahandleservice.domain.model.device.DevEntity;
import com.unicom.iotdatahandleservice.domain.model.message.PropSetMsg;
import com.unicom.iotdatahandleservice.domain.model.message.PropSetTimeoutCheckMsg;
import com.unicom.iotdatahandleservice.enums.DevMsgTypeEnum;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;


import java.util.HashMap;
import java.util.Map;
import java.util.TimerTask;

import static java.util.stream.Collectors.toMap;

/**
 * 下发消息监听
 *
 * @author GuoHuixu
 */
@Slf4j
@Component
public class PropSetMsgListener {

    @Resource
    private GlobalDataEntity globalDataEntity;

    public void propSetCmdListen() {

        PropSetMsg propSetMsg = new PropSetMsg();
        propSetMsg.setDevMsgType(DevMsgTypeEnum.PROPERTY_SET);
        propSetMsg.setMessageId("2");
        propSetMsg.setDeviceLabel("A0");
        propSetMsg.setPropSetMap(new HashMap<>());
        propSetMsg.getPropSetMap().put("a80", "0.67");
        propSetMsg.getPropSetMap().put("a81", "0.67");
        propSetMsg.getPropSetMap().put("a105", "0.67");

        log.info("<PropSetMsgListener> PropSetMsg sending timeout: {}", JSONUtil.toJsonStr(propSetMsg));
        // 判断当前设备标识是否在设备处理实体群组中，不在舍弃。
        String deviceLabel = propSetMsg.getDeviceLabel();
        HashMap<String, DevEntity> deviceEntityMap = globalDataEntity.getDevEntityMap();
        if (StrUtil.isBlank(deviceLabel) || !deviceEntityMap.containsKey(deviceLabel)) {
            //返回设备标识错误信息
            log.warn("<PropSetMsgListener> PropSetMsg devLabel is wrong: {}", JSONUtil.toJsonStr(propSetMsg));
            return;
        }
        DevEntity devEntity = deviceEntityMap.get(deviceLabel);
        if (devEntity.getPropSetMsg() != null) {
            //返回设备上一条设置还未完成错误信息
            log.warn("<PropSetMsgListener> Last PropSetMsg is still handling!");
            return;
        }
        if (propSetMsg.getPropSetMap().isEmpty()) {
            //返回属性设置为空的错误信息
            log.warn("<PropSetMsgListener> PropSetMsg propSetMap is empty: {}", JSONUtil.toJsonStr(propSetMsg));
            return;
        }
        propSetMsg.setDevEntity(devEntity);
        propSetMsg.setPropSetResultMap(propSetMsg.getPropSetMap().entrySet().stream().collect(
                toMap(Map.Entry::getKey, entry -> PropSetMsg.SetResult.SEND_TIMEOUT)));
        /*propSetMsg.setPropSetResultMap(propSetMsg.getPropSetMap().entrySet().stream().collect(
                toMap(Map.Entry::getKey, entry -> {
                    if(devEntity.getPropMap().containsKey(entry.getKey())){
                        return PropSetMsg.SetResult.SEND_TIMEOUT;
                    } else {
                        return PropSetMsg.SetResult.NONE_EXIST;
                    }
                })));*/
        devEntity.setPropSetMsg(propSetMsg);
        globalDataEntity.getSysCmdMsgs().add(propSetMsg);

        TimerTask timerTask = new TimerTask() {
            @Override
            public void run() {
                PropSetTimeoutCheckMsg propSetTimeoutCheckMsg = new PropSetTimeoutCheckMsg(devEntity, propSetMsg);
                propSetTimeoutCheckMsg.setDeviceLabel(deviceLabel);
                propSetTimeoutCheckMsg.setDevMsgType(DevMsgTypeEnum.PROPERTY_SET_TIMEOUT_CHECK);
                propSetTimeoutCheckMsg.setMsgTimeStamp(propSetMsg.getTime().getTime());
                globalDataEntity.getSysCmdMsgs().add(propSetTimeoutCheckMsg);
            }
        };
        propSetMsg.getTimer().schedule(timerTask, propSetMsg.getTime());
    }
}
