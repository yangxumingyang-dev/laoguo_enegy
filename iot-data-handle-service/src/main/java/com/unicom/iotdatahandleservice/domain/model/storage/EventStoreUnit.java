package com.unicom.iotdatahandleservice.domain.model.storage;

import com.unicom.iotdatahandleservice.domain.model.device.EventUnit;
import com.unicom.iotdatahandleservice.domain.model.message.DevMsg;
import com.unicom.iotdatahandleservice.domain.model.message.MsgEventUnit;
import com.unicom.iotdatahandleservice.domain.model.message.MsgItemUnit;
import com.unicom.iotdatahandleservice.enums.VarTypeEnum;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

/**
 * 属性值存储类
 *
 * @author GuoHuixu
 */
@Getter
@Setter
public class EventStoreUnit extends DataStoreUnit {

    /** 事件标识 */
    private String eventLabel;

    /** 时间戳 */
    private Long timestamp;

    /** 存储值 */
    private Map<String, Object> storeValue = new HashMap<>();

    public EventStoreUnit(DevMsg devMsg, @NotNull EventUnit eventUnit, @NotNull MsgEventUnit msgEventUnit) {
        super(devMsg, eventUnit.getEventConfigData().getShortId(), VarTypeEnum.EVENT);
        this.eventLabel = eventUnit.getEventConfigData().getEventLabel();
        this.timestamp = msgEventUnit.getTimestamp();
        eventUnit.getItemMap().forEach(((itemLabel, itemUnit) -> {
            MsgItemUnit msgItemUnit = itemUnit.getMsgItemUnit();
            if(msgItemUnit != null) {
                this.storeValue.put(itemLabel, msgItemUnit.getCurrentValue());
            }
        }));
    }

    public EventStoreUnit(@NotNull EventUnit eventUnit) {
        super(eventUnit.getEventConfigData().getShortId(), VarTypeEnum.EVENT);
        this.eventLabel = eventUnit.getEventConfigData().getEventLabel();
        this.timestamp = eventUnit.getTimestamp();
        eventUnit.getItemMap().forEach(((itemLabel, itemUnit) -> this.storeValue.put(itemLabel, itemUnit.getCurrentValue())));
    }
}
