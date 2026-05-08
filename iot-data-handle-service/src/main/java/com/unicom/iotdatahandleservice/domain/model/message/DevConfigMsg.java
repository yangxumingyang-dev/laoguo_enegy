package com.unicom.iotdatahandleservice.domain.model.message;

import com.unicom.iotdatahandleservice.domain.model.config.DevConfig;
import lombok.Getter;
import lombok.Setter;

/**
 * 设备配置消息
 *
 * @author GuoHuixu
 */
@Getter
@Setter
public class DevConfigMsg extends DevMsg{

    /** 操作模式 */
    private CmdModeEnum cmdMode;

    /** 添加更新或删除设备处理实体集合，空为删除 */
    private DevConfig devConfig;

    /** 关联的设备配置实体类 */
    private DevConfigCmd devConfigCmd;

    @Getter
    public enum CmdModeEnum {
        PUT,
        REMOVE
    }
}
