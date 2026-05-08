package com.unicom.iotdatahandleservice.domain.constant;

/**
 * 消息处理参数
 *
 * @author GuoHuixu
 */
public interface DataFormatParams {

    /**
     * 字符串默认长度
     */
    int STRING_DEFAULT_LENGTH = 200;

    /**
     * 字符串最大长度
     */
    int STRING_MAX_LENGTH = 4096;

    /**
     * 单精度浮点数默认小数位数
     */
    int FLOAT_DEFAULT_DIGITS = 2;

    /**
     * 单精度浮点数最大小数位数
     */
    int FLOAT_MAX_DIGITS = 8;

    /**
     * 双精度浮点数默认小数位数
     */
    int DOUBLE_DEFAULT_DIGITS = 2;

    /**
     * 双精度浮点数最大小数位数
     */
    int DOUBLE_MAX_DIGITS = 16;
}
