package com.unicom.iotdatahandleservice.domain.model.config;

import com.unicom.iotdatahandleservice.domain.model.dataformat.DataFormat;
import lombok.Getter;
import lombok.Setter;

/**
 * 事件数据项设置数据
 *
 * @author GuoHuixu
 */
@Getter
@Setter
public class ItemConfigData {

    /** 事件数据项标识 */
    private String itemLabel;

    /** 数据类型 */
    //private DataTypeEnum dataType;

    /** 数据格式 */
    private DataFormat dataFormat;

}
