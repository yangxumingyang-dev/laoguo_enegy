package com.unicom.iotdatahandleservice.domain.model.dataformat;

import com.unicom.iotdatahandleservice.enums.DataTypeEnum;
import lombok.Getter;
import lombok.Setter;

/**
 * 布尔型数据格式
 *
 * @author GuoHuixu
 */
@Getter
@Setter
public class BoolDataFormat extends DataFormat{

    public BoolDataFormat() {
        super.setDataType(DataTypeEnum.BOOL);
    }

    /** true的名称 */
    private String trueName;

    /** false的名称 */
    private String falseName;

    /** true的值 */
    private String trueValue;

    /** false的值 */
    private String falseValue;
}
