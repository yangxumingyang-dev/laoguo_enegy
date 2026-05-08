package com.unicom.iotdatahandleservice.domain.model.dataformat;

import com.unicom.iotdatahandleservice.enums.DataTypeEnum;
import lombok.Getter;
import lombok.Setter;

/**
 * 数组型数据格式
 *
 * @author GuoHuixu
 */
@Getter
@Setter
public class ArrayDataFormat extends DataFormat{

    public ArrayDataFormat() {
        super.setDataType(DataTypeEnum.ARRAY);
    }

    public DataFormat subDataFormat;

}
