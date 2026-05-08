package com.unicom.iotdatahandleservice.domain.model.storage;

import com.unicom.iotdatahandleservice.domain.model.device.PropUnit;
import com.unicom.iotdatahandleservice.domain.model.message.DevMsg;
import com.unicom.iotdatahandleservice.domain.model.message.MsgPropUnit;
import com.unicom.iotdatahandleservice.enums.VarTypeEnum;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

/**
 * 属性值存储类
 *
 * @author GuoHuixu
 */
@Getter
@Setter
public class PropStoreUnit extends DataStoreUnit {

    /** 属性标识 */
    private String propLabel;

    /** 时间戳 */
    private Long timestamp;

    /** 存储值 */
    private Object storeValue;

    /** 值变化标志位 */
    private boolean valueChangedFlag;

    public PropStoreUnit(DevMsg devMsg, @NotNull PropUnit propUnit, @NotNull MsgPropUnit msgPropUnit) {
        super(devMsg, propUnit.getPropConfigData().getShortId(), VarTypeEnum.PROPERTY);
        this.valueChangedFlag = true;
        this.propLabel = propUnit.getPropConfigData().getPropLabel();
        this.timestamp = msgPropUnit.getTimestamp();
        this.storeValue = msgPropUnit.getCurrentValue();
        /*if(this.valueChangedFlag) {
            this.storeValue = propUnit.getCurrentValue();
        } else {
            this.storeValue = propUnit.getTmpPropValue();
        }*/
    }

    public PropStoreUnit(@NotNull PropUnit propUnit) {
        super(propUnit.getPropConfigData().getShortId(), VarTypeEnum.PROPERTY);
        this.valueChangedFlag = true;
        this.propLabel = propUnit.getPropConfigData().getPropLabel();
        this.timestamp = propUnit.getTimestamp();
        this.storeValue = propUnit.getCurrentValue();
        /*if(propUnit.isNewTimeFlag()) {
            this.storeValue = propUnit.getCurrentValue();
        } else {
            this.storeValue = propUnit.getTmpPropValue();
        }*/
    }
}
