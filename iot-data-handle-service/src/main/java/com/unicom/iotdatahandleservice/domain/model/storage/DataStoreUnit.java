package com.unicom.iotdatahandleservice.domain.model.storage;

import com.unicom.iotdatahandleservice.domain.model.message.DevMsg;
import com.unicom.iotdatahandleservice.enums.VarTypeEnum;
import lombok.Getter;
import lombok.Setter;

/**
 * 数据存储抽象类
 *
 * @author GuoHuixu
 */
@Getter
@Setter
public abstract class DataStoreUnit {

    /** 消息Id */
    private DevMsg devMsg;

    /** 存储Id */
    private String storeId;

    /** 变量类别 */
    private VarTypeEnum varType;


    public DataStoreUnit(DevMsg devMsg, String storeId, VarTypeEnum varType) {
        this.devMsg = devMsg;
        this.storeId = storeId;
        this.varType = varType;
    }

    public DataStoreUnit(String storeId, VarTypeEnum varType) {
        this.storeId = storeId;
        this.varType = varType;
    }
}
