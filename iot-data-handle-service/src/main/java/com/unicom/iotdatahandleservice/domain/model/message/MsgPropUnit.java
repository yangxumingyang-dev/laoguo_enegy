package com.unicom.iotdatahandleservice.domain.model.message;

import lombok.Getter;
import lombok.Setter;

/**
 * 上报消息属性单元
 *
 * @author GuoHuixu
 */
@Getter
@Setter
public class MsgPropUnit {

    /** 属性单元 */
    //private PropUnit propUnit;

    /** 属性标识 */
    private String propLabel;

    /** 新时间戳标志位 */
    private boolean newTimeFlag;

    /** 时间戳 */
    private Long timestamp = 0L;

    /** 当前值 */
    private Object currentValue;

}
