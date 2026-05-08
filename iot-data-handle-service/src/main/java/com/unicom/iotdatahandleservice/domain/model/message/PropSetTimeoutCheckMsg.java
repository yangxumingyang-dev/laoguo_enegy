package com.unicom.iotdatahandleservice.domain.model.message;

import com.unicom.iotdatahandleservice.domain.model.device.DevEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 属性下发超时检查消息
 *
 * @author GuoHuixu
 */
@Getter
@Setter
public class PropSetTimeoutCheckMsg extends DevMsg {

    /** 关联属性设置消息 */
    private PropSetMsg propSetMsg;

    public PropSetTimeoutCheckMsg(DevEntity devEntity, PropSetMsg propSetMsg) {
        super.setDevEntity(devEntity);
        this.propSetMsg = propSetMsg;
    }
}
