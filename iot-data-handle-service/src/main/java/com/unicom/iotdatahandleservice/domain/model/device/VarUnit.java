package com.unicom.iotdatahandleservice.domain.model.device;

import com.unicom.iotdatahandleservice.enums.VarTypeEnum;
import lombok.Getter;
import lombok.Setter;

/**
 * 变量单元
 *
 * @author GuoHuixu
 */
@Getter
@Setter
public abstract class VarUnit {

    /** 变量类型 */
    private VarTypeEnum varType;

}
