package com.unicom.iotdatahandleservice.domain.model.dataformat;

import com.unicom.iotdatahandleservice.enums.DataTypeEnum;
import lombok.Getter;
import lombok.Setter;

/**
 * 整型数据格式
 *
 * @author GuoHuixu
 */
@Getter
@Setter
public class IntDataFormat extends DataFormat{

    public IntDataFormat() {
        super.setDataType(DataTypeEnum.INT);
    }

}
