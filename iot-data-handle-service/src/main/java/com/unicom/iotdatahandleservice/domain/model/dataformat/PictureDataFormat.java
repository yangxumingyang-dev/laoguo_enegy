package com.unicom.iotdatahandleservice.domain.model.dataformat;

import com.unicom.iotdatahandleservice.enums.DataTypeEnum;
import lombok.Getter;
import lombok.Setter;

/**
 * 图片型数据格式
 *
 * @author GuoHuixu
 */
@Getter
@Setter
public class PictureDataFormat extends DataFormat{

    public PictureDataFormat() {
        super.setDataType(DataTypeEnum.PICTURE);
    }

    /** minio地址 */
    private String hostUrl;

}
