package com.unicom.iotdatahandleservice.domain.model.message;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;

/**
 * 实时上报消息
 *
 * @author GuoHuixu
 */
@Getter
@Setter
public class RealtimeReportMsg extends DevMsg {

    /** 属性值 */
    private ArrayList<MsgPropUnit> msgPropUnits = new ArrayList<>();

    /** 事件值 */
    private ArrayList<MsgEventUnit> msgEventUnits = new ArrayList<>();

}
