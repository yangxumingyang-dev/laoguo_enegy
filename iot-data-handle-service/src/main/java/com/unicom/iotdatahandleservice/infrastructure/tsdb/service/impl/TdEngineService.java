package com.unicom.iotdatahandleservice.infrastructure.tsdb.service.impl;

import com.unicom.iotdatahandleservice.application.entity.GlobalDataEntity;
import com.unicom.iotdatahandleservice.domain.model.dataformat.DataFormat;
import com.unicom.iotdatahandleservice.domain.model.device.DevEntity;
import com.unicom.iotdatahandleservice.domain.model.device.EventUnit;
import com.unicom.iotdatahandleservice.domain.model.device.ItemUnit;
import com.unicom.iotdatahandleservice.domain.model.device.PropUnit;
import com.unicom.iotdatahandleservice.enums.DataTypeEnum;
import com.unicom.iotdatahandleservice.infrastructure.enums.TdColumnType;
import com.unicom.iotdatahandleservice.infrastructure.tsdb.entity.TSDBDevBatchEntity;
import com.unicom.iotdatahandleservice.infrastructure.tsdb.entity.TSDBRecordEntity;
import com.unicom.iotdatahandleservice.infrastructure.tsdb.service.ITdEngineService;
import com.unicom.iotdatahandleservice.starter.config.TSDBConfig;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Map;

/**
 * TDengine核心操作实现类
 * 所有能力均为【运行时动态执行】，完美适配业务中实时建表、实时改结构的需求
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TdEngineService implements ITdEngineService {

    @Resource
    private GlobalDataEntity globalDataEntity;

    @Resource
    private TSDBConfig tsdbConfig;

    @Resource
    private Connection conn;

    // 拼接完整表名：TDengine必须格式 库名.表名
    @NotNull
    @Contract(pure = true)
    private String getFullTableName(String tableName) {
        return tsdbConfig.getTdDbName() + "." + tableName;
    }

    @NotNull
    private Boolean stmtExecute(String sql) {
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            return true;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

//    /**
//     * 运行时动态创建数据库 - 不存在则创建
//     */
//    @Override
//    public void createDatabaseIfNotExists() {
//        String createDbSql = String.format("CREATE DATABASE IF NOT EXISTS %s KEEP %d DAYS 10 BLOCKS 6 UPDATE 1",
//                tsdbConfig.getTdDbName(), tsdbConfig.getDataKeepDays());
//        stmtExecute(createDbSql);
//        log.info("TDengine动态创建数据库成功:{}", tsdbConfig.getTdDbName());
//    }

    /**
     * 运行时动态创建超级表 - 不存在则创建
     */
    @Override
    public void createStableIfNotExists(DevEntity devEntity) {
        // 先确保数据库存在
        //this.createDatabaseIfNotExists();
        String stableName = getStableName(devEntity);
        // TDengine超级表语法：数据列 + 标签列
        StringBuilder createStableSql = new StringBuilder(String.format("CREATE STABLE IF NOT EXISTS %s (ts %s",
                stableName, TdColumnType.TIMESTAMP.getType()));
        for (PropUnit propUnit : devEntity.getPropMap().values()) {
            createStableSql.append(", ").append(propUnit.getPropConfigData().getPropLabel()).append(" ")
                    .append(this.getColumnType(propUnit.getPropConfigData().getDataFormat().getDataType()));
        }
        createStableSql.append(String.format(") TAGS (device_label %s, thing_model %s)",
                TdColumnType.VARCHAR_32.getType(), TdColumnType.VARCHAR_32.getType()));
        stmtExecute(createStableSql.toString());
        log.info("TDengine动态创建超级表完成:{}", stableName);

        for (EventUnit eventUnit : devEntity.getEventMap().values()) {
            stableName = getStableName(devEntity, eventUnit);
            // TDengine超级表语法：数据列 + 标签列
            createStableSql = new StringBuilder(String.format("CREATE STABLE IF NOT EXISTS %s (ts %s",
                    stableName, TdColumnType.TIMESTAMP.getType()));
            for (ItemUnit itemUnit : eventUnit.getItemMap().values()) {
                createStableSql.append(", ").append(itemUnit.getItemConfigData().getItemLabel()).append(" ")
                        .append(this.getColumnType(itemUnit.getItemConfigData().getDataFormat().getDataType()));
            }
            createStableSql.append(String.format(") TAGS (device_label %s, thing_model %s)",
                    TdColumnType.VARCHAR_32.getType(), TdColumnType.VARCHAR_32.getType()));
            stmtExecute(createStableSql.toString());
            log.info("TDengine动态创建超级表完成:{}", stableName);
        }
    }

    /**
     * 运行时动态创建子表 - 不存在则创建
     */
    @Override
    public void createSubTableIfNotExists(DevEntity devEntity) {
        // 先确保超级表存在
        this.createStableIfNotExists(devEntity);
        String stableName = getStableName(devEntity);
        String subTableName = getSubTableName(devEntity);
        // 基于超级表创建子表，绑定标签值
        String createSubTableSql = String.format("CREATE TABLE IF NOT EXISTS %s USING %s TAGS ('%s', '%s')",
                subTableName, stableName, devEntity.getDevLabel(), devEntity.getThingModelName());
        stmtExecute(createSubTableSql);
        log.info("TDengine动态创建子表完成:{}", subTableName);
        for (EventUnit eventUnit : devEntity.getEventMap().values()) {
            stableName = getStableName(devEntity, eventUnit);
            subTableName = getSubTableName(devEntity, eventUnit);
            createSubTableSql = String.format("CREATE TABLE IF NOT EXISTS %s USING %s TAGS ('%s', '%s')",
                    subTableName, stableName, devEntity.getDevLabel(), devEntity.getThingModelName());
            stmtExecute(createSubTableSql);
            log.info("TDengine动态创建子表完成:{}", subTableName);
        }
    }

    @NotNull
    private String getStableName(@NotNull DevEntity devEntity) {
        return getFullTableName(devEntity.getThingModelName() + "_props");
    }

    @NotNull
    private String getStableName(@NotNull DevEntity devEntity, @NotNull EventUnit eventUnit) {
        return getFullTableName(devEntity.getThingModelName() + "_" + eventUnit.getEventConfigData().getEventLabel().toLowerCase());
    }

    @NotNull
    private String getSubTableName(@NotNull DevEntity devEntity) {
        return getFullTableName(devEntity.getDevLabel() + "_props");
    }

    @NotNull
    private String getSubTableName(@NotNull DevEntity devEntity, @NotNull EventUnit eventUnit) {
        return getFullTableName(devEntity.getDevLabel() + "_" + eventUnit.getEventConfigData().getEventLabel().toLowerCase());
    }

    @NotNull
    private String getSubTableName(@NotNull String devLabel) {
        return devLabel.toLowerCase() + "_props";
    }

    @NotNull
    private String getSubTableName(@NotNull String devLabel, @NotNull EventUnit eventUnit) {
        return devLabel + "_" + eventUnit.getEventConfigData().getEventLabel().toLowerCase();
    }

    private String getColumnType(@NotNull DataTypeEnum dataType) {
        return switch (dataType) {
            case BOOL -> TdColumnType.BOOL.getType();
            case INT -> TdColumnType.INT.getType();
            case LONG -> TdColumnType.LONG.getType();
            case FLOAT -> TdColumnType.FLOAT.getType();
            case DOUBLE -> TdColumnType.DOUBLE.getType();
            case TEXT, PICTURE, ARRAY, OBJECT -> TdColumnType.VARCHAR_255.getType();
        };
    }

//    /**
//     * 运行时动态修改表结构 - 给超级表新增字段，所有子表自动同步
//     */
//    @Override
//    public void updateStable(@NotNull DevEntity devEntity) {
//        String stableName = getFullTableName(devEntity.getThingModelName() + "_props");
//        for (PropUnit propUnit : devEntity.getPropMap().values()) {
//            this.addColumnToStable(stableName, propUnit.getPropConfigData().getPropLabel(), this.getColumnType(propUnit.getPropConfigData().getDataFormat().getDataType()));
//        }
//        for (EventUnit eventUnit : devEntity.getEventMap().values()) {
//            stableName = getFullTableName(devEntity.getThingModelName() + "_event");
//            for (ItemUnit itemUnit : eventUnit.getItemMap().values()) {
//                this.addColumnToStable(stableName, itemUnit.getItemConfigData().getItemLabel(), this.getColumnType(itemUnit.getItemConfigData().getDataFormat().getDataType()));
//            }
//        }
//    }

//    /**
//     * 给超级表新增字段
//     * 先校验字段是否存在，不存在才新增，避免重复报错
//     */
//    private void addColumnToStable(String stableName, String columnName, String columnType) {
//        // 校验字段是否已存在
//        Integer columnCount = null;
//        try {
//            columnCount = jdbcTemplate.queryForObject("DESCRIBE " + stableName + " " + columnName, Integer.class);
//        } catch (Exception e) {
//            // 查询异常=字段不存在，正常流程
//        }
//        if (columnCount == null) {
//            String alterSql = String.format("ALTER TABLE %s ADD COLUMN %s %s", stableName, columnName, columnType);
//            jdbcTemplate.execute(alterSql);
//            log.info("TDengine动态新增字段完成:{} 字段:{} 类型:{}", stableName, columnName, columnType);
//        } else {
//            log.info("TDengine字段已存在，无需重复新增:{} 字段:{}", stableName, columnName);
//        }
//    }

    /**
     * 核心：一站式高效批量写入，事务控制+分批次+预编译SQL，极致性能
     * 所有前置操作自动执行，调用方只需传入数据即可，无任何前置依赖
     */
    @Override
    @Transactional(rollbackFor = Exception.class) // 手动事务控制，批量写入核心
    public void batchInsert(@NotNull Map<String, TSDBDevBatchEntity> tsdbDevBatchEntityMap) {

        PreparedStatement pstmt;
        try {
            for (TSDBDevBatchEntity tsdbDevBatchEntity : tsdbDevBatchEntityMap.values()) {
                String devLabel = tsdbDevBatchEntity.getDevLabel();
                String subTableName = this.getSubTableName(devLabel);
                DevEntity devEntity = globalDataEntity.getDevEntityMap().get(devLabel);
                StringBuilder sql = new StringBuilder(String.format("INSERT INTO %s (tbname, ts", getStableName(devEntity)));
                StringBuilder sqlPlus = new StringBuilder(") VALUES (?,?");
                for (PropUnit propUnit : devEntity.getPropMap().values()) {
                    sql.append(", ").append(propUnit.getPropConfigData().getPropLabel());
                    sqlPlus.append(",?");
                }
                sql.append(sqlPlus).append(")");
                try {
                    pstmt = conn.prepareStatement(sql.toString());
                    List<DataFormat> dataFormats = devEntity.getPropMap().values().stream().map(propUnit -> propUnit.getPropConfigData().getDataFormat()).toList();
                    for (TSDBRecordEntity propRecord : tsdbDevBatchEntity.getPropRecordEntities()) {
                        pstmt.setString(1, subTableName);
                        pstmt.setLong(2, propRecord.getTimestamp());
                        for (int i = 0; i < propRecord.getVarValues().length; i++) {
                            switch (dataFormats.get(i).getDataType()) {
                                case BOOL -> pstmt.setBoolean(i + 3, (boolean) propRecord.getVarValues()[i]);
                                case INT -> pstmt.setInt(i + 3, (int) propRecord.getVarValues()[i]);
                                case LONG -> pstmt.setLong(i + 3, (long) propRecord.getVarValues()[i]);
                                case FLOAT -> pstmt.setFloat(i + 3, (float) propRecord.getVarValues()[i]);
                                case DOUBLE -> pstmt.setDouble(i + 3, (double) propRecord.getVarValues()[i]);
                                default -> pstmt.setString(i + 3, (String) propRecord.getVarValues()[i]);
                            }
                        }
                        pstmt.addBatch();
                    }
                    pstmt.executeBatch();
                } catch (SQLException e) {
                    System.out.println(e.getMessage());
                    throw new RuntimeException(e);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
