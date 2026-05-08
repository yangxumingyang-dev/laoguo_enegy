package com.unicom.iotdatahandleservice.domain.model.dataformat;

import com.unicom.iotdatahandleservice.domain.constant.DataFormatParams;
import com.unicom.iotdatahandleservice.enums.DataTypeEnum;
import lombok.Getter;
import lombok.Setter;

/**
 * 文本型数据格式
 *
 * @author GuoHuixu
 */
@Getter
@Setter
public class TextDataFormat extends DataFormat{

    public TextDataFormat() {
        super.setDataType(DataTypeEnum.TEXT);
    }

    private int stringLength = DataFormatParams.STRING_DEFAULT_LENGTH;

}
