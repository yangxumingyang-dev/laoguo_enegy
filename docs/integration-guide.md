# 联调与调用指南

## 1. 启动依赖

- JDK 21（[pom.xml](../pom.xml) 已锁定）。
- TDengine：默认连 `127.0.0.1:6041` WebSocket 口，账号 `root/taosdata`，库 `demo`（[application.yml](../iot-data-handle-service/src/main/resources/application.yml)）。
- MQTT Broker：默认 `tcp://localhost:1883`，client-id `iot-data-handle-service`（同上 yml）；当前代码尚未真正订阅 topic，启动只验证连接。
- 启动方式：

```bash
mvn -pl iot-data-handle-service -am spring-boot:run
```

## 2. 端到端最小调用顺序

```mermaid
sequenceDiagram
participant Client as Client
participant Service as iot-data-handle-service
participant Tdb as TDengine

Client->>Service: 1) DEVICE_CONFIG (PUT)
Service->>Tdb: CREATE STABLE / CREATE TABLE
Service-->>Client: devConfigResultMap=CONFIG_SUCCESS

Client->>Service: 2) BATCH_REPORT
Service->>Tdb: INSERT INTO {devLabel}_props 批量
Service-->>Client: 无显式响应

Client->>Service: 3) PROPERTY_SET (DEVICE)
Service->>Service: 加入 sendingPropUnits，3s 超时计时
Client->>Service: 4) PROPERTY_REPORT (新值)
Service->>Service: 命中 valueEqualCheck -> SEND_SUCCESS
Client->>Service: 5) PROPERTY_SET_REPLY result=success
Service-->>Client: propSetResultMap=SEND_SUCCESS
```

## 3. 自演练（无外部依赖）

启动后会自动跑 [RunnerTest.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/starter/runner/RunnerTest.java)：

- 注册 1000 个 `A` 系列设备 + 4 个 `B` 系列设备（各带 102 属性 / 10 事件 / 100 数据项）。
- 每秒生成 2000 条 `BATCH_REPORT`，可观察控制台打印的 `MsgNum` 与 `RecordNum`。
- 同时触发一次 `PROPERTY_SET` 自测；该自测使用 `messageId="2"`，可作为对接示例参考。

## 4. 排错清单

| 症状 | 可能原因 | 排查点 |
|---|---|---|
| TDengine 启动失败 / 连接拒绝 | TDengine 未开 6041 WebSocket、用户名密码错 | [TSDBConfig.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/starter/config/TSDBConfig.java) 的 `host/port`；TDengine 服务端 `taosadapter` 是否启动 |
| `MqttClient` 启动报错 | Broker 未起 / 鉴权失败 | [application.yml](../iot-data-handle-service/src/main/resources/application.yml) 中 `mqtt.broker-url/username/password` |
| 上报无落盘 | 设备没先 `DEVICE_CONFIG`、属性 label 拼错、时间戳重复或回退 | 控制台 `MsgNum` 增加但 `RecordNum` 不增 |
| 属性下发永远超时 | `propSource=DEVICE` 但设备未回执也未上报新值 | 检查回执 `messageId` 是否一致 |
| 配置批量超时 | `time` 默认 2s 不够大批量建表使用 | 调整 `DevConfigCmd.time` 或拆批 |
| BOOL 解析失败 | 上报值与 `trueValue/falseValue` 不一致（大小写不敏感比较，但需完全匹配字符串） | 调整配置或上报值 |
| 浮点数被四舍五入 | `decimalDigits` 过小 | 调整 `FloatDataFormat.decimalDigits` / `DoubleDataFormat.decimalDigits` |
| ARRAY/OBJECT 落盘是 JSON 字符串 | 由 [DataStorageProcess.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/application/utils/DataStorageProcess.java) `dataConvert` 强制 `JSONUtil.toJsonStr` | 这是预期行为 |

## 5. 关键源代码定位

- 消息分发：[MainCycle.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/application/handler/MainCycle.java) 的 `msgHandle`
- 系统命令：[SysCmdMsgHandler.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/application/handler/impl/SysCmdMsgHandler.java)
- 实时上报：[RealtimeMsgHandler.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/application/handler/impl/RealtimeMsgHandler.java)
- 数据值校验：[DataValueProcess.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/application/utils/DataValueProcess.java)
- 落盘缓冲：[DataStorageHandler.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/application/handler/impl/DataStorageHandler.java)
- TDengine 写入：[TdEngineService.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/infrastructure/tsdb/service/impl/TdEngineService.java) 的 `batchInsert`
