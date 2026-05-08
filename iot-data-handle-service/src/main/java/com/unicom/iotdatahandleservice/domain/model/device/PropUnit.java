package com.unicom.iotdatahandleservice.domain.model.device;

import com.unicom.iotdatahandleservice.domain.model.config.PropConfigData;
import com.unicom.iotdatahandleservice.domain.model.message.MsgPropUnit;
import com.unicom.iotdatahandleservice.domain.model.storage.PropStoreUnit;
import lombok.Getter;
import lombok.Setter;

import java.util.LinkedList;

/**
 * 属性单元
 *
 * @author GuoHuixu
 */
@Getter
@Setter
public class PropUnit extends VarUnit {

    /** 属性设置数据 */
    private PropConfigData propConfigData;

    /** 序号 */
    private int index;

    /** 时间戳 */
    private Long timestamp = 0L;

    /** 最新值 */
    private Object currentValue;

    /** 临时属性存储队列 */
    private LinkedList<PropStoreUnit> tmpPropStoreUnits = new LinkedList<>();

    /** 当前下发消息 */
    private PropSet propSet;

    /** 数据处理过程值 */
    private Object tmpPropValue;

    /** 关联处理中消息属性单元 */
    private MsgPropUnit msgPropUnit;

    private long historyTimeStamp = 0L;

    private Object historyValue;
}
