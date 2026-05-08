package com.unicom.iotdatahandleservice.domain.model.config;

import com.unicom.iotdatahandleservice.domain.model.dataformat.DataFormat;
import com.unicom.iotdatahandleservice.enums.DataStorageModeEnum;
import com.unicom.iotdatahandleservice.enums.NullValueTreatmentEnum;
import com.unicom.iotdatahandleservice.enums.PropSourceEnum;
import lombok.Getter;
import lombok.Setter;

/**
 * 属性设置数据
 *
 * @author GuoHuixu
 */
@Getter
@Setter
public class PropConfigData {

    /** 属性标识 */
    private String propLabel;

    /** 存储识别码，共八位（64进制）：4~7位为设备号，3位为P，0~2位为变量号 */
    private String ShortId;

    /** 数据来源 */
    private PropSourceEnum propSource;

    /** 存储模式 */
    private DataStorageModeEnum storageMode;

    /** 空值处理方式 */
    private NullValueTreatmentEnum nullValueTreatment = NullValueTreatmentEnum.DISCARD;

    /** 数据格式 */
    private DataFormat dataFormat;

}
