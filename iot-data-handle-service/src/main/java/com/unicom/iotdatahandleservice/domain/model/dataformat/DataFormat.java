package com.unicom.iotdatahandleservice.domain.model.dataformat;

import com.unicom.iotdatahandleservice.enums.DataTypeEnum;
import lombok.Getter;
import lombok.Setter;

/**
 * 数据格式
 *
 * @author GuoHuixu
 */
@Getter
@Setter
public abstract class DataFormat {

    private DataTypeEnum dataType;
}
