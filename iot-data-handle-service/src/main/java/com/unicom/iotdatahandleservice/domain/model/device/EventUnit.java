package com.unicom.iotdatahandleservice.domain.model.device;

import com.unicom.iotdatahandleservice.domain.model.config.EventConfigData;
import com.unicom.iotdatahandleservice.domain.model.message.MsgEventUnit;
import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;

/**
 * 事件单元
 *
 * @author GuoHuixu
 */
@Getter
@Setter
public class EventUnit {

    /** 事件设置数据 */
    private EventConfigData eventConfigData;

    /** 序号 */
    private int index;

    /** 时间戳 */
    private Long timestamp = 0L;

    /** 数据项单元字典 */
    private HashMap<String, ItemUnit> itemMap = new HashMap<>();

    /** 正在处理的消息变量单元，仅在作为出参算法时设置 */
    private MsgEventUnit msgEventUnit;

    /** 变量所属设备实体对象 */
    //private DeviceEntity deviceEntity;

    private long historyTimeStamp = 0L;
}
