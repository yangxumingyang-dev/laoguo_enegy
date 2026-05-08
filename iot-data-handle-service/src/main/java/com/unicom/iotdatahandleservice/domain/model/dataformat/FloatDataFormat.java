package com.unicom.iotdatahandleservice.domain.model.dataformat;

import com.unicom.iotdatahandleservice.domain.constant.DataFormatParams;
import com.unicom.iotdatahandleservice.enums.DataTypeEnum;
import lombok.Getter;
import lombok.Setter;

/**
 * 单精度浮点型数据格式
 *
 * @author GuoHuixu
 */
@Getter
@Setter
public class FloatDataFormat extends DataFormat{

    public FloatDataFormat() {
        super.setDataType(DataTypeEnum.FLOAT);
    }

    private int decimalDigits = DataFormatParams.FLOAT_DEFAULT_DIGITS;

}
