# 工程全景分析

## 1. 项目定位

`energy-management-backend` 是一个 IoT 数据采集与时序入库后端，核心职责：

- 接收设备配置指令，动态在 TDengine 建超级表/子表。
- 接收设备实时上报（属性、事件、状态、批量），做格式校验和落库。
- 接收下行属性设置指令，并通过设备回执判定下发是否成功。
- 当前**没有 REST/Swagger 接口**，所有交互都是「消息对象 + 全局队列」模式，MQTT/Kafka/RabbitMQ 客户端依赖已引入但订阅入口尚未接线。

## 2. 模块结构

- 根聚合：[pom.xml](../pom.xml)
- 依赖治理：[dependency-management/pom.xml](../dependency-management/pom.xml)
- 业务模块：[iot-data-handle-service/pom.xml](../iot-data-handle-service/pom.xml)
  - 启动入口：[IotDataHandleServiceApplication.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/IotDataHandleServiceApplication.java)
  - 配置：MQTT [MqttClientConfig.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/starter/config/MqttClientConfig.java)、TDengine [TSDBConfig.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/starter/config/TSDBConfig.java)
  - 应用层（Application Layer）：
    - 主循环 [MainCycle.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/application/handler/MainCycle.java)
    - 系统命令处理 [SysCmdMsgHandler.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/application/handler/impl/SysCmdMsgHandler.java)
    - 实时上报处理 [RealtimeMsgHandler.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/application/handler/impl/RealtimeMsgHandler.java)
    - 数据存储处理 [DataStorageHandler.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/application/handler/impl/DataStorageHandler.java)
    - 全局数据中枢 [GlobalDataEntity.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/application/entity/GlobalDataEntity.java)
    - 数据值/存储工具：[DataValueProcess.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/application/utils/DataValueProcess.java)、[DataStorageProcess.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/application/utils/DataStorageProcess.java)
  - 监听层（Performance Layer，相当于「入口适配器」）：
    - 设备配置入口 [DevConfigListener.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/performance/listener/DevConfigListener.java)
    - 属性下发入口 [PropSetMsgListener.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/performance/listener/PropSetMsgListener.java)
    - 实时上报入口 [RealtimeMsgListener.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/performance/listener/RealtimeMsgListener.java)（当前为空壳，预留 Kafka/MQTT 接线）
  - 领域层（Domain Layer）：
    - 设备实体工厂 [DevEntityFactory.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/domain/service/DevEntityFactory.java)
    - TDengine 表工厂 [TSDBDevVarFactory.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/domain/service/TSDBDevVarFactory.java)
    - 消息模型 `domain/model/message/*`、设备模型 `domain/model/device/*`、配置模型 `domain/model/config/*`、数据格式 `domain/model/dataformat/*`
  - 基础设施（Infrastructure Layer）：
    - TDengine 持久化 [TdEngineService.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/infrastructure/tsdb/service/impl/TdEngineService.java)

## 3. 启动与运行模型

```mermaid
flowchart LR
boot[SpringBootApp] --> runner[DeviceDataServiceRunner]
runner --> runnerTest[RunnerTest]
runnerTest --> mainCycle[MainCycle]
mainCycle --> msgThread[MsgHandleThread]
mainCycle --> storageThread[StorageHandleThread]
msgThread --> sysCmdQ[(sysCmdMsgs Queue)]
msgThread --> rtQ[(realtimeReportMsgs Queue)]
storageThread --> tdEngine[TdEngineBatchInsert]
```

- 启动后通过 [DeviceDataServiceRunner.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/starter/runner/DeviceDataServiceRunner.java) 触发 [RunnerTest.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/starter/runner/RunnerTest.java) 完成压测式自演练。
- `MainCycle.runCycle()` 启动两条工作线程：
  - **消息线程** `msgHandleCycle()`：循环 poll `sysCmdMsgs` 与 `realtimeReportMsgs`，按 `DevMsgTypeEnum` 路由到 `SysCmdMsgHandler` 或 `RealtimeMsgHandler`，并写入临时存储。
  - **存储线程** `storageHandleCycle()`：积攒到 `DataStorageParams.BATCH_SAVE_MUNBER` 或被强制刷盘后，调用 `DataStorageHandler.saveList()` -> `TdEngineService.batchInsert()`。

## 4. 队列与消息分类

`GlobalDataEntity`（[GlobalDataEntity.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/application/entity/GlobalDataEntity.java)）维护四组核心容器：

- `devEntityMap`：设备 label -> `DevEntity`（运行时设备模型）。
- `sysCmdMsgs`：系统命令队列（设备配置、属性下发、回执、超时检查）。
- `realtimeReportMsgs`：实时上报队列（属性、事件、状态、批量）。
- `tsdbDevBatchEntityMap`：批量待写入 TDengine 的缓冲。

`DevMsgTypeEnum`（[DevMsgTypeEnum.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/enums/DevMsgTypeEnum.java)）定义全部消息类型，路由规则在 `MainCycle.msgHandle()` 中：

- `DEVICE_CONFIG / PROPERTY_SET / PROPERTY_SET_REPLY / DEVICE_CONFIG_TIMEOUT_CHECK / PROPERTY_SET_TIMEOUT_CHECK` -> `SysCmdMsgHandler`
- `STATUS_REPORT / PROPERTY_REPORT / EVENT_REPORT / BATCH_REPORT` -> `RealtimeMsgHandler`

## 5. 设备配置与建表流程

```mermaid
sequenceDiagram
participant Caller as Caller
participant Listener as DevConfigListener
participant Q as sysCmdMsgs
participant Handler as SysCmdMsgHandler
participant Factory as DevEntityFactory
participant Tdb as TdEngineService

Caller->>Listener: devConfigMsgGenerate(DevConfigCmd)
Listener->>Listener: putDevConfigs / removeDevLabels
alt 该设备已存在
  Listener->>Q: 入队 DevConfigMsg
  Q->>Handler: poll DEVICE_CONFIG
  Handler->>Factory: put / remove
  Factory->>Tdb: createStableIfNotExists / createSubTableIfNotExists
else 新设备
  Listener->>Factory: put 直接建实体
  Factory->>Tdb: 建超级表与子表
end
Handler->>Listener: updateFinishedCheck
```

- 关键超时：`DevConfigCmd.time = now + 2000ms`，超时未处理完 -> `CONFIG_TIMEOUT`。

## 6. 属性下发流程

```mermaid
sequenceDiagram
participant Caller as Caller
participant Listener as PropSetMsgListener
participant Q as sysCmdMsgs
participant Handler as SysCmdMsgHandler
participant Device as Device
participant RTHandler as RealtimeMsgHandler

Caller->>Listener: propSetCmdListen(PropSetMsg)
Listener->>Q: 入队 PROPERTY_SET
Q->>Handler: poll
Handler->>Handler: 校验 propLabel 与 dataFormat
alt PropSource = MANUAL
  Handler->>Handler: 直接更新本地 propUnit + 立即落盘
else PropSource = DEVICE
  Handler->>Device: 等待设备 PROPERTY_SET_REPLY 或上报新值
  Device-->>RTHandler: 上报最新属性值
  RTHandler->>RTHandler: valueEqualCheck -> SEND_SUCCESS
  Device-->>Handler: PROPERTY_SET_REPLY result=success
end
Handler->>Listener: 超时定时器命中 -> SEND_TIMEOUT
```

- 关键超时：`PropSetMsg.time = now + 3000ms`。
- 单设备并发限制：`devEntity.propSetMsg != null` 时新指令直接拒绝（防止覆盖中的下发）。

## 7. 实时上报流程

```mermaid
flowchart TB
input[RealtimeReportMsg] --> queue[(realtimeReportMsgs)]
queue --> handler[RealtimeMsgHandler.handle]
handler --> propLoop[属性循环]
handler --> eventLoop[事件循环]
propLoop --> emptyCheck[propEmptyCheck]
emptyCheck --> timeCheck[propTimeCheck]
timeCheck --> valueProcess[propValueProcess]
valueProcess --> storage[DataStorageProcess.storeValueProcess]
storage --> batch[TSDBDevBatchEntity]
batch --> tdb[TdEngineService.batchInsert]
```

校验顺序（缺一不可）：

1. 设备 label 必须在 `devEntityMap` 中。
2. 属性 label 必须在 `devEntity.propMap` 中。
3. `currentValue` 不能为 null。
4. `timestamp` 不能与上一次相同（同时间舍弃，旧时间在 `NO_STORAGE` 模式下舍弃）。
5. 数据值通过 `DataValueProcess.dataProcess()` 按 `DataFormat` 校验/转型，失败舍弃。

## 8. TDengine 表结构约定

由 [TdEngineService.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/infrastructure/tsdb/service/impl/TdEngineService.java) 自动建表：

- 属性超级表名：`{thingModelName}_props`
- 属性子表名：`{devLabel}_props`
- 事件超级表名：`{thingModelName}_{eventLabel}`
- 事件子表名：`{devLabel}_{eventLabel}`
- TAGS：`device_label VARCHAR(32)`、`thing_model VARCHAR(32)`
- 字段类型映射（`DataTypeEnum` -> TDengine）：
  - BOOL -> BOOL
  - INT -> INT
  - LONG -> BIGINT
  - FLOAT -> FLOAT
  - DOUBLE -> DOUBLE
  - TEXT / PICTURE / ARRAY / OBJECT -> VARCHAR(255)（ARRAY/OBJECT 以 JSON 字符串落盘）

## 9. 关键状态枚举一览

| 枚举 | 值 | 含义 |
|---|---|---|
| `DevMsgTypeEnum` | PROPERTY_REPORT / EVENT_REPORT / PROPERTY_SET / PROPERTY_SET_REPLY / BATCH_REPORT / HISTORY_REPORT / METHOD_INVOKE / STATUS_REPORT / DEVICE_CONFIG / DEVICE_CONFIG_TIMEOUT_CHECK / PROPERTY_SET_TIMEOUT_CHECK | 消息类型 |
| `DataTypeEnum` | BOOL / INT / LONG / FLOAT / DOUBLE / TEXT / PICTURE / ARRAY / OBJECT | 数据类型 |
| `PropSourceEnum` | DEVICE / MANUAL | 属性写源 |
| `DataStorageModeEnum` | NO_STORAGE / CONTINUOUS / METABOLIC | 存储策略；事件无 METABOLIC，按 CONTINUOUS 处理 |
| `NullValueTreatmentEnum` | DISCARD / NORMAL_VALUE / CURRENT_VALUE | 空值处理 |
| `RunningStatusEnum` | ONLINE / OFFLINE | 运行状态 |
| `PropSetMsg.SetResult` | SEND_SUCCESS / SEND_TIMEOUT / NONE_EXIST / WRONG_VALUE | 下发结果 |
| `DevConfigCmd.ConfigResult` | CONFIG_SUCCESS / CONFIG_TIMEOUT / NONE_PARAMETERS | 配置结果 |
| `DevConfigMsg.CmdModeEnum` | PUT / REMOVE | 配置操作 |
