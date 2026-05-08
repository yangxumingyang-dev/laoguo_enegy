package com.unicom.iotdatahandleservice.domain.model.message;

import lombok.Getter;
import lombok.Setter;

/**
 * 消息事件数据项单元
 *
 * @author GuoHuixu
 */
@Getter
@Setter
public class MsgItemUnit {

    /** 事件数据项单元 */
    //private ItemUnit itemUnit;

    /** 所属消息事件单元 */
    private MsgEventUnit msgEventUnit;

    /** 当前值 */
    private Object currentValue;

//    public MsgItemUnit(ItemUnit itemUnit, Object currentValue) {
//        this.itemUnit = itemUnit;
//        this.currentValue = currentValue;
//    }

    public MsgItemUnit(Object currentValue) {
        this.currentValue = currentValue;
    }
}
