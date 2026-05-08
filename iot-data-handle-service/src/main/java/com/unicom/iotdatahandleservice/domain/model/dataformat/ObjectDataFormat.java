package com.unicom.iotdatahandleservice.domain.model.dataformat;

import com.unicom.iotdatahandleservice.enums.DataTypeEnum;
import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

/**
 * 对象型数据格式
 *
 * @author GuoHuixu
 */
@Getter
@Setter
public class ObjectDataFormat extends DataFormat{

    public ObjectDataFormat() {
        super.setDataType(DataTypeEnum.OBJECT);
    }

    private Map<String, DataFormat> dataFormatMap = new HashMap<>();

    /*private List<SubObject> subObjects = new ArrayList<>();

    @Data
    public static class SubObject{

        private String label;

        private DataFormat dataFormat;
    }*/
}
