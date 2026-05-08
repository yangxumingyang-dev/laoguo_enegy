package com.unicom.iotdatahandleservice.application.utils;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.unicom.iotdatahandleservice.domain.model.dataformat.*;
import com.unicom.iotdatahandleservice.domain.model.device.EventUnit;
import com.unicom.iotdatahandleservice.domain.model.device.PropSet;
import com.unicom.iotdatahandleservice.domain.model.device.PropUnit;
import com.unicom.iotdatahandleservice.domain.model.message.MsgEventUnit;
import com.unicom.iotdatahandleservice.domain.model.message.MsgItemUnit;
import com.unicom.iotdatahandleservice.enums.DataTypeEnum;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 属性值处理
 *
 * @author GuoHuixu
 */
@Component
public class DataValueProcess {

    /**
     * 数据处理
     * @param dataFormat 数据格式
     * @param data 数据值
     * @return 处理后的数据值
     */
    public Object dataProcess(@NotNull DataFormat dataFormat, Object data) {

        DataTypeEnum dataType = dataFormat.getDataType();
        try {
            switch (dataType) {
                case ARRAY -> {
                    return arrayProcess(dataFormat, data);
                }
                case OBJECT -> {
                    return objectProcess(dataFormat, data);
                }
                default -> {
                    return basicProcess(dataFormat, data);
                }
            }
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 数组数据处理
     * @param dataFormat 数据格式
     * @param data 数据值
     * @return 处理后的数据值
     */
    public Object arrayProcess(DataFormat dataFormat, Object data) {

        ArrayDataFormat arrayDataFormat = (ArrayDataFormat) dataFormat;
        JSONArray objArray = JSONUtil.parseArray(data);
        if (CollUtil.isEmpty(objArray)) {
            return null;
        }
        DataFormat subDataFormat = arrayDataFormat.getSubDataFormat();
        List<Object> dataArray = new ArrayList<>(objArray.size());
        for (Object object : objArray) {
            Object result = dataProcess(subDataFormat, object);
            if (Objects.nonNull(result)) {
                dataArray.add(result);
            }
        }
        return dataArray;
    }

    /**
     * 对象数据处理
     * @param dataFormat 数据格式
     * @param data 数据值
     * @return 处理后的数据值
     */
    public Object objectProcess(DataFormat dataFormat, Object data) {

        ObjectDataFormat objectDataFormat = (ObjectDataFormat) dataFormat;

        JSONObject dataObj = data instanceof JSONObject ? (JSONObject)data : JSONUtil.parseObj(data.toString(),true,false);
        if (CollUtil.isEmpty(Collections.singleton(dataObj))) {
            return null;
        }
        dataObj.forEach((key, value) -> {
            if (objectDataFormat.getDataFormatMap().containsKey(key)) {
                Object result = dataProcess(objectDataFormat.getDataFormatMap().get(key), value);
                dataObj.set(key, result);
            } else {
                dataObj.remove(key);
            }
        });
        return dataObj;
    }

    /**
     * 基础数据处理
     * @param dataFormat 数据格式
     * @param data 数据值
     * @return 处理后的数据值
     */
    public Object basicProcess(@NotNull DataFormat dataFormat, Object data) {

        switch (dataFormat.getDataType()) {
            case BOOL -> data = boolProcess(dataFormat, data);
            case INT -> data = Integer.parseInt(data.toString());
            // 先尝试转为long，若不报错再转为字符串。解决前端精度缺失问题
            //case LONG -> data = String.valueOf(Long.parseLong(data.toString()));
            case LONG -> data = Long.parseLong(data.toString());
            case FLOAT -> data = floatProcess(dataFormat, data);
            case DOUBLE -> data = doubleProcess(dataFormat, data);
            case TEXT -> data = textProcess(dataFormat, data);
            //case PICTURE -> data = pictureProcess(data);
            default -> data = null;
        }
        return data;
    }

    /**
     * 布尔数据处理
     * @param dataFormat 数据格式
     * @param data 数据值
     * @return 处理后的数据值
     */
    public Object boolProcess(DataFormat dataFormat, @NotNull Object data) {

        BoolDataFormat boolDataFormat = (BoolDataFormat) dataFormat;
        if (!(boolDataFormat.getTrueValue().equalsIgnoreCase(data.toString()) || boolDataFormat.getFalseValue().equalsIgnoreCase(data.toString()))) {
            return null;
        }
        return data;
    }

    /**
     * 单精度浮点数据处理
     * @param dataFormat 数据格式
     * @param data 数据值
     * @return 处理后的数据值
     */
    private @NotNull Object floatProcess(DataFormat dataFormat, @NotNull Object data) {

        FloatDataFormat floatDataFormat = (FloatDataFormat) dataFormat;
        BigDecimal bigDecimal = new BigDecimal(data.toString());
        int decimalDigits = floatDataFormat.getDecimalDigits();
        // 转为Float，四舍五入
        return bigDecimal.setScale(decimalDigits, RoundingMode.HALF_UP).floatValue();
    }

    /**
     * 双精度浮点数处理
     * @param dataFormat 数据格式
     * @param data 数据值
     * @return 处理后的数据值
     */
    private @NotNull Object doubleProcess(DataFormat dataFormat, @NotNull Object data) {

        DoubleDataFormat doubleDataFormat = (DoubleDataFormat) dataFormat;
        BigDecimal bigDecimal = new BigDecimal(data.toString());
        int decimalDigits = doubleDataFormat.getDecimalDigits();
        // 转为Double，四舍五入
        return bigDecimal.setScale(decimalDigits, RoundingMode.HALF_UP).doubleValue();
    }

    /**
     * 字符串处理
     * @param dataFormat 数据格式
     * @param data 数据值
     * @return 处理后的数据值
     */
    private @NotNull Object textProcess(DataFormat dataFormat, @NotNull Object data) {

        TextDataFormat textDataFormat = (TextDataFormat) dataFormat;
        int stringLength = Math.min(textDataFormat.getStringLength(), data.toString().length());
        // 根据长度截取
        return data.toString().substring(0, stringLength);
    }

    /**
     * 检测属性值是否相等
     * @param propUnit 当前属性值
     * @param propSet 下发属性值
     * @return true-不相等；false-相等
     */
    public boolean valueEqualCheck(@NotNull PropUnit propUnit, @NotNull PropSet propSet) {

        String oriValue = propUnit.getCurrentValue().toString();
        String setValue = propSet.getValue().toString();
        return oriValue.equals(setValue);
    }

    /**
     * 事件数据项赋值，将消息中的事件信息同步到事件实体中
     * @param eventUnit 事件实体
     * @param msgEventUnit 上报消息事件值实体
     */
    public void eventUnitSet(@NotNull EventUnit eventUnit, @NotNull MsgEventUnit msgEventUnit) {
        eventUnit.setTimestamp(msgEventUnit.getTimestamp());
        eventUnit.getItemMap().forEach(((itemLabel, itemUnit) -> {
            MsgItemUnit msgItemUnit = itemUnit.getMsgItemUnit();
            if(msgItemUnit != null) {
                itemUnit.setCurrentValue(msgItemUnit.getCurrentValue());
            }
        }));
    }
}
