package com.unicom.iotdatahandleservice.domain.model.message;

import com.unicom.iotdatahandleservice.enums.RunningStatusEnum;
import lombok.Getter;
import lombok.Setter;

/**
 * 设备状态上报消息
 *
 * @author GuoHuixu
 */
@Getter
@Setter
public class StatusReportMsg extends DevMsg {

    /** 运行状态 */
    private RunningStatusEnum runningStatus;

}
