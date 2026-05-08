package com.unicom.iotdatahandleservice.domain.model.dataformat;


import com.unicom.iotdatahandleservice.domain.constant.DataFormatParams;
import com.unicom.iotdatahandleservice.enums.DataTypeEnum;
import lombok.Getter;
import lombok.Setter;

/**
 * 双精度浮点型数据格式
 *
 * @author GuoHuixu
 */
@Getter
@Setter
public class DoubleDataFormat extends DataFormat{

    public DoubleDataFormat() {
        super.setDataType(DataTypeEnum.DOUBLE);
    }

    private int decimalDigits = DataFormatParams.DOUBLE_DEFAULT_DIGITS;

}
