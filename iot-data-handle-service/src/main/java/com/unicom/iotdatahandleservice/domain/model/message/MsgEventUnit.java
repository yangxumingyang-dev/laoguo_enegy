package com.unicom.iotdatahandleservice.domain.model.message;

import lombok.Getter;
import lombok.Setter;

import java.util.Map;

/**
 * 上报消息事件单元
 *
 * @author GuoHuixu
 */
@Getter
@Setter
public class MsgEventUnit {

    /** 事件标识 */
    private String eventLabel;

    /** 时间戳 */
    private Long timestamp = 0L;

    /** 新时间戳标志位 */
    private boolean newTimeFlag;

    /** 事件数据项值字典 */
    private Map<String, MsgItemUnit> msgItemMap;

}
