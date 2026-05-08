package com.unicom.iotdatahandleservice.domain.model.device;

import com.unicom.iotdatahandleservice.domain.model.config.ItemConfigData;
import com.unicom.iotdatahandleservice.domain.model.message.MsgItemUnit;
import lombok.Getter;
import lombok.Setter;

/**
 * 事件数据项单元
 *
 * @author GuoHuixu
 */
@Getter
@Setter
public class ItemUnit extends VarUnit {

    /** 事件数据项配置数据 */
    private ItemConfigData itemConfigData;

    /** 当前值 */
    private Object currentValue;

    /** 关联处理中消息数据项单元 */
    private MsgItemUnit msgItemUnit;

    private Object historyValue;

}
