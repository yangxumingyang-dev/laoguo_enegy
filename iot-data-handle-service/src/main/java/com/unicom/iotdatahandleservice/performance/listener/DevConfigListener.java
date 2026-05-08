package com.unicom.iotdatahandleservice.performance.listener;

import com.unicom.iotdatahandleservice.application.entity.GlobalDataEntity;
import com.unicom.iotdatahandleservice.domain.model.config.DevConfig;
import com.unicom.iotdatahandleservice.domain.model.device.DevEntity;
import com.unicom.iotdatahandleservice.domain.model.message.DevConfigCmd;
import com.unicom.iotdatahandleservice.domain.model.message.DevConfigMsg;
import com.unicom.iotdatahandleservice.domain.service.DevEntityFactory;
import com.unicom.iotdatahandleservice.domain.service.TSDBDevVarFactory;
import com.unicom.iotdatahandleservice.enums.DevMsgTypeEnum;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 设备配置监听类
 *
 * @author GuoHuixu
 */
@Slf4j
@Component
public class DevConfigListener {

    @Resource
    private GlobalDataEntity globalDataEntity;

    @Resource
    private DevEntityFactory devEntityFactory;

    @Resource
    private TSDBDevVarFactory tsdbDevVarFactory;

    /*@RabbitListener(bindings = @QueueBinding(
                    value = @Queue(value = "device.config.event.data.queue", durable = "true", autoDelete = "false"),
                    exchange = @Exchange(value = "device.config.event.topic", type = ExchangeTypes.TOPIC),
                    key = {"#"}))
    public void devConfigCmdListen(DevConfigCmd devConfigCmd) {

        this.devConfigMsgGenerate(devConfigCmd);
        System.out.println(new SimpleDateFormat("HH:mm:ss:SSS").format(new Date()) +
                "- Device configuration command received: " + JSONUtil.toJsonStr(devConfigCmd));
        log.info("<DevConfigListener> Device configuration command received: " + JSONUtil.toJsonStr(devConfigCmd));
    }*/

    public void devConfigMsgGenerate(@NotNull DevConfigCmd devConfigCmd) {

        Set<String> devLabelSet = devConfigCmd.getHandlingDevConfigs();
        List<DevConfigMsg> devConfigMsgs = new ArrayList<>();

        if (devConfigCmd.getPutDevConfigs().isEmpty() && devConfigCmd.getRemoveDevLabels().isEmpty()) {
            //返回无配置信息错误
            return;
        }

        devConfigCmd.getPutDevConfigs().forEach(devConfig -> {
            //防止设备配置信息重复
            if (!devLabelSet.contains(devConfig.getDevLabel())) {
                String devLabel = devConfig.getDevLabel();
                if (globalDataEntity.getDevEntityMap().containsKey(devLabel)) {
                    DevConfigMsg devConfigMsg = new DevConfigMsg();
                    devConfigMsg.setDevMsgType(DevMsgTypeEnum.DEVICE_CONFIG);
                    devConfigMsg.setCmdMode(DevConfigMsg.CmdModeEnum.PUT);
                    devConfigMsg.setDeviceLabel(devLabel);
                    devConfigMsg.setDevMsgType(DevMsgTypeEnum.DEVICE_CONFIG);
                    devConfigMsg.setDevConfig(devConfig);
                    devConfigMsg.setDevConfigCmd(devConfigCmd);
                    devLabelSet.add(devConfig.getDevLabel());
                    devConfigMsgs.add(devConfigMsg);
                    devConfigCmd.getDevConfigResultMap().put(devLabel, DevConfigCmd.ConfigResult.CONFIG_TIMEOUT);
                } else {
                    DevEntity devEntity = devEntityFactory.put(devConfig);
                    tsdbDevVarFactory.put(devEntity);
                    devConfigCmd.getDevConfigResultMap().put(devLabel, DevConfigCmd.ConfigResult.CONFIG_SUCCESS);
                }
            }
        });
        devConfigCmd.getRemoveDevLabels().forEach(devLabel-> {
            //防止设备配置信息重复
            if (!devLabelSet.contains(devLabel)) {
                if (globalDataEntity.getDevEntityMap().containsKey(devLabel)) {
                    DevConfigMsg devConfigMsg = new DevConfigMsg();
                    devConfigMsg.setDevMsgType(DevMsgTypeEnum.DEVICE_CONFIG);
                    devConfigMsg.setCmdMode(DevConfigMsg.CmdModeEnum.REMOVE);
                    devConfigMsg.setDeviceLabel(devLabel);
                    devConfigMsg.setDevMsgType(DevMsgTypeEnum.DEVICE_CONFIG);
                    devConfigMsg.setDevConfig(new DevConfig());
                    devConfigMsg.setDevConfigCmd(devConfigCmd);
                    devLabelSet.add(devLabel);
                    devConfigMsgs.add(devConfigMsg);
                    devConfigCmd.getDevConfigResultMap().put(devLabel, DevConfigCmd.ConfigResult.CONFIG_TIMEOUT);
                } else {
                    devConfigCmd.getDevConfigResultMap().put(devLabel, DevConfigCmd.ConfigResult.CONFIG_SUCCESS);
                }
            }
        });
        if (!devLabelSet.isEmpty()) {
            //devConfigCmd.setHandlingDevConfigs(Collections.synchronizedSet(devLabelSet));
            TimerTask timerTask = new TimerTask() {
                @Override
                public void run() {
                    devConfigCmd.updateFinishedCheck(true);
                }
            };
            devConfigCmd.getTimer().schedule(timerTask, devConfigCmd.getTime());
            globalDataEntity.getSysCmdMsgs().addAll(devConfigMsgs);
        } else {
            devConfigCmd.updateFinishedCheck(true);
        }
    }
}