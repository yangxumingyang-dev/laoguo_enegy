package com.unicom.iotdatahandleservice.application.handler;

import com.unicom.iotdatahandleservice.domain.model.message.DevMsg;
import com.unicom.iotdatahandleservice.domain.model.storage.DevRecordUnit;

/**
 * 消息处理接口
 *
 * @author GuoHuixu
 */
public interface IDeviceMsgHandler {

    void handle(DevMsg devMsg, DevRecordUnit devRecordUnit);
}
