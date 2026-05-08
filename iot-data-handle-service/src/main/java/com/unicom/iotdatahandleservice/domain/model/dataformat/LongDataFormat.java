package com.unicom.iotdatahandleservice.domain.model.dataformat;

import com.unicom.iotdatahandleservice.enums.DataTypeEnum;
import lombok.Getter;
import lombok.Setter;

/**
 * 长整型数据格式
 *
 * @author GuoHuixu
 */
@Getter
@Setter
public class LongDataFormat extends DataFormat{

    public LongDataFormat() {
        super.setDataType(DataTypeEnum.LONG);
    }

}
