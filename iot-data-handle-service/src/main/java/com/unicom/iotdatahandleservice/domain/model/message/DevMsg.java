package com.unicom.iotdatahandleservice.domain.model.message;

import com.unicom.iotdatahandleservice.domain.model.device.DevEntity;
import com.unicom.iotdatahandleservice.enums.DevMsgTypeEnum;
import lombok.Getter;
import lombok.Setter;

/**
 * 历史上报消息
 *
 * @author GuoHuixu
 */
@Getter
@Setter
public abstract class DevMsg {

    /** 消息ID */
    private String messageId;

    /** 设备标识 */
    private String deviceLabel;

    /** 消息类型 */
    private DevMsgTypeEnum devMsgType;

    /** 关联设备处理实体 */
    private DevEntity devEntity;

    /**
     * 消息时间戳
     * 实时和历史上报消息没有时间戳的情况下为消息接收时间
     * 属性下发消息没有时间戳的情况下为消息接收时间
     */
    private long msgTimeStamp;

}
