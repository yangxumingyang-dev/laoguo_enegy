package com.unicom.iotdatahandleservice.performance.listener;

import com.unicom.iotdatahandleservice.application.entity.GlobalDataEntity;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * 实时消息监听
 *
 * @author GuoHuixu
 */
@Component
public class RealtimeMsgListener {

    @Resource
    GlobalDataEntity globalDataEntity;

    /*@KafkaListener(topics = {""})
    public void realtimeMsgListen(@NotNull ConsumerRecord<String, DevMsg> consumerRecord) {

        DevMsg devMsg = consumerRecord.value();
    }*/
}