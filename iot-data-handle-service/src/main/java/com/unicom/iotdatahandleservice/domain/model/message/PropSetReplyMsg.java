package com.unicom.iotdatahandleservice.domain.model.message;

import lombok.Getter;
import lombok.Setter;

/**
 * 属性下发返回消息
 *
 * @author GuoHuixu
 */
@Getter
@Setter
public class PropSetReplyMsg extends DevMsg {

    /** 结果 */
    private String result;
}
