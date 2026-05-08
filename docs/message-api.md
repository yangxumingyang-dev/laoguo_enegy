# 接口文档（消息协议版）

> 当前服务**没有 HTTP 接口**，对接方式是构造下列消息对象并放入 `GlobalDataEntity` 队列，或调用对应 Listener 方法。等 MQTT/Kafka 接线落地后，可直接把这些 JSON 作为消息载荷下发。

## 通用约定

- 消息基类：`DevMsg`（见 [DevMsg.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/domain/model/message/DevMsg.java)），所有消息共用以下字段：
  - `messageId` (string)：消息唯一 ID，下发-回执必须一致。
  - `deviceLabel` (string)：设备唯一标识。
  - `devMsgType` (enum)：见 `DevMsgTypeEnum`。
  - `msgTimeStamp` (long, ms)：消息时间戳；上报/下发若未提供则取接收时刻。
- 时间戳单位：毫秒（与 `System.currentTimeMillis()` 对齐）。
- JSON 字段名与 Java 字段名一致（驼峰）。

---

## 1. 设备配置接口（DEVICE_CONFIG）

- 入口：`DevConfigListener.devConfigMsgGenerate(DevConfigCmd)`（[DevConfigListener.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/performance/listener/DevConfigListener.java)）
- 用途：批量「新增/更新设备」与「删除设备」，实时反映到 `devEntityMap` 与 TDengine 表结构。
- 入参对象：`DevConfigCmd`（[DevConfigCmd.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/domain/model/message/DevConfigCmd.java)）

### 1.1 字段说明

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `putDevConfigs` | `List<DevConfig>` | 否 | 需新增/更新的设备配置数组 |
| `removeDevLabels` | `List<string>` | 否 | 需删除的设备 label 数组；与 `putDevConfigs` 至少一个非空 |
| `time` | Date | 否 | 处理超时阈值，默认 `now + 2000ms` |
| `devConfigResultMap` | `Map<devLabel, ConfigResult>` | 输出 | 处理结果：CONFIG_SUCCESS / CONFIG_TIMEOUT |

`DevConfig`（[DevConfig.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/domain/model/config/DevConfig.java)）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `thingModelName` | string | 是 | 物模型名（决定 TDengine 超级表名） |
| `devLabel` | string | 是 | 设备唯一标识（决定子表名，TDengine 子表名会强制 `toLowerCase()`） |
| `propConfigData` | `List<PropConfigData>` | 是 | 属性配置；推荐包含 `runningStatus` 文本属性以承载运行状态 |
| `eventConfigs` | `List<EventConfig>` | 否 | 事件配置 |

`PropConfigData`（[PropConfigData.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/domain/model/config/PropConfigData.java)）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `propLabel` | string | 是 | 属性标识，对应 TDengine 列名 |
| `shortId` | string | 否 | 8 位 64 进制存储识别码 |
| `propSource` | enum | 是 | DEVICE 或 MANUAL；MANUAL 下发即落盘 |
| `storageMode` | enum | 是 | NO_STORAGE / CONTINUOUS / METABOLIC |
| `nullValueTreatment` | enum | 否 | DISCARD（默认）/ NORMAL_VALUE / CURRENT_VALUE |
| `dataFormat` | object | 是 | 数据格式，见下文 |

`EventConfig` -> `eventConfigData` + `itemConfigData[]`（[EventConfig.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/domain/model/config/EventConfig.java)、[ItemConfigData.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/domain/model/config/ItemConfigData.java)）。

### 1.2 DataFormat 类型矩阵

| `dataType` | 必填子字段 | 说明 |
|---|---|---|
| BOOL | `trueValue`、`falseValue`（`trueName`、`falseName` 可选） | 上报值需大小写不敏感地等于 trueValue/falseValue |
| INT | 无 | 直接 `Integer.parseInt` |
| LONG | 无 | 直接 `Long.parseLong` |
| FLOAT | `decimalDigits`（默认见 `DataFormatParams`） | `BigDecimal.HALF_UP` 截断 |
| DOUBLE | `decimalDigits` | 同上 |
| TEXT | `stringLength` | 超长截断 |
| ARRAY | `subDataFormat`（任意子格式） | JSON 数组 |
| OBJECT | `dataFormatMap`（key->子 DataFormat） | 多余 key 会被丢弃 |
| PICTURE | `hostUrl` | 图片地址（当前 `basicProcess` 未启用） |

### 1.3 调用示例

```json
{
  "putDevConfigs": [
    {
      "thingModelName": "A",
      "devLabel": "A0",
      "propConfigData": [
        {
          "propLabel": "runningStatus",
          "shortId": "A0runningStatus",
          "propSource": "DEVICE",
          "storageMode": "CONTINUOUS",
          "dataFormat": { "dataType": "TEXT", "stringLength": 32 }
        },
        {
          "propLabel": "a0",
          "shortId": "A0a0",
          "propSource": "DEVICE",
          "storageMode": "CONTINUOUS",
          "dataFormat": {
            "dataType": "BOOL",
            "trueValue": "true",
            "falseValue": "false"
          }
        },
        {
          "propLabel": "a60",
          "propSource": "DEVICE",
          "storageMode": "CONTINUOUS",
          "dataFormat": { "dataType": "FLOAT", "decimalDigits": 3 }
        }
      ],
      "eventConfigs": [
        {
          "eventConfigData": {
            "eventLabel": "h0",
            "storageMode": "CONTINUOUS"
          },
          "itemConfigData": [
            { "itemLabel": "p0", "dataFormat": { "dataType": "DOUBLE", "decimalDigits": 2 } }
          ]
        }
      ]
    }
  ],
  "removeDevLabels": []
}
```

返回（同对象内 `devConfigResultMap` 字段被填充，2s 内未完成则为 `CONFIG_TIMEOUT`）：

```json
{ "devConfigResultMap": { "A0": "CONFIG_SUCCESS" } }
```

---

## 2. 属性下发接口（PROPERTY_SET）

- 入口：`PropSetMsgListener`（[PropSetMsgListener.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/performance/listener/PropSetMsgListener.java)）；外部应构造 `PropSetMsg` 并调用入口或入队 `sysCmdMsgs`。
- 入参：`PropSetMsg`（[PropSetMsg.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/domain/model/message/PropSetMsg.java)）

### 2.1 字段说明

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `messageId` | string | 是 | 与回执对齐 |
| `deviceLabel` | string | 是 | 必须存在于 `devEntityMap` |
| `devMsgType` | enum | 是 | `PROPERTY_SET` |
| `propSetMap` | `Map<propLabel, value>` | 是 | 待下发属性集合，不可为空 |
| `time` | Date | 否 | 下发判定超时，默认 `now + 3000ms` |
| `propSetResultMap` | `Map<propLabel, SetResult>` | 输出 | SEND_SUCCESS / SEND_TIMEOUT / NONE_EXIST / WRONG_VALUE |

并发约束：当 `devEntity.propSetMsg != null` 时新指令立即拒绝，不入队。

### 2.2 调用示例

请求：

```json
{
  "messageId": "2",
  "deviceLabel": "A0",
  "devMsgType": "PROPERTY_SET",
  "propSetMap": {
    "a80": "0.67",
    "a81": "0.67",
    "a105": "0.67"
  }
}
```

可能的处理结果：

```json
{
  "propSetResultMap": {
    "a80": "SEND_SUCCESS",
    "a81": "SEND_TIMEOUT",
    "a105": "NONE_EXIST"
  }
}
```

判定规则：

- 属性不在 `devEntity.propMap` -> `NONE_EXIST`。
- 值为 null 或解析失败 -> `WRONG_VALUE`。
- `propSource = MANUAL` -> 立即写入本地并落盘，置 `SEND_SUCCESS`。
- `propSource = DEVICE` -> 加入 `sendingPropUnits`，等待：
  - 设备上报新值且与下发值相等 -> `SEND_SUCCESS`。
  - 收到 `PROPERTY_SET_REPLY` 且 `result=success` -> 全部置 `SEND_SUCCESS`。
  - 3s 超时 -> `SEND_TIMEOUT`。

---

## 3. 属性下发回执（PROPERTY_SET_REPLY）

- 入参：`PropSetReplyMsg`（[PropSetReplyMsg.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/domain/model/message/PropSetReplyMsg.java)）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `messageId` | string | 是 | 必须与对应 `PropSetMsg.messageId` 相同，否则忽略 |
| `deviceLabel` | string | 是 | 设备 |
| `devMsgType` | enum | 是 | `PROPERTY_SET_REPLY` |
| `result` | string | 是 | `success` 或其它（非 success 不会标记成功） |

调用示例：

```json
{
  "messageId": "2",
  "deviceLabel": "A0",
  "devMsgType": "PROPERTY_SET_REPLY",
  "result": "success"
}
```

---

## 4. 实时上报接口（PROPERTY_REPORT / EVENT_REPORT / BATCH_REPORT）

- 入参：`RealtimeReportMsg`（[RealtimeReportMsg.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/domain/model/message/RealtimeReportMsg.java)）
- 入队：`globalDataEntity.realtimeReportMsgs.offer(msg)`；MQTT 接线后建议按 topic 命名 `iot/{thingModel}/{devLabel}/report`。

### 4.1 字段说明

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `deviceLabel` | string | 是 | 必须存在 |
| `devMsgType` | enum | 是 | `PROPERTY_REPORT` 仅属性 / `EVENT_REPORT` 仅事件 / `BATCH_REPORT` 同时含属性与事件 |
| `msgTimeStamp` | long | 否 | 没有则按接收时刻 |
| `msgPropUnits` | `List<MsgPropUnit>` | 视类型 | PROPERTY/BATCH 时必填 |
| `msgEventUnits` | `List<MsgEventUnit>` | 视类型 | EVENT/BATCH 时必填 |

`MsgPropUnit`（[MsgPropUnit.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/domain/model/message/MsgPropUnit.java)）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `propLabel` | string | 是 | 必须在 `propMap` |
| `timestamp` | long | 是 | 与上次相同舍弃 |
| `currentValue` | object | 是 | 类型按 `DataFormat`，复杂类型可传 JSON 字符串 |

`MsgEventUnit`（[MsgEventUnit.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/domain/model/message/MsgEventUnit.java)）：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `eventLabel` | string | 是 | 必须在 `eventMap` |
| `timestamp` | long | 是 | 同上 |
| `msgItemMap` | `Map<itemLabel, MsgItemUnit>` | 是 | 缺失 itemLabel 会以 null 填充 |

### 4.2 调用示例

批量上报：

```json
{
  "deviceLabel": "A0",
  "devMsgType": "BATCH_REPORT",
  "msgTimeStamp": 1715180400000,
  "msgPropUnits": [
    { "propLabel": "runningStatus", "timestamp": 1715180400000, "currentValue": "ONLINE" },
    { "propLabel": "a0",  "timestamp": 1715180400000, "currentValue": "true" },
    { "propLabel": "a60", "timestamp": 1715180400000, "currentValue": 0.067 },
    { "propLabel": "a100","timestamp": 1715180400000, "currentValue": "[0.41,0.42,0.43]" },
    { "propLabel": "a101","timestamp": 1715180400000, "currentValue": "{\"s0\":0.36,\"s1\":0.37}" }
  ],
  "msgEventUnits": [
    {
      "eventLabel": "h0",
      "timestamp": 1715180400000,
      "msgItemMap": {
        "p0": { "currentValue": "0.36" }
      }
    }
  ]
}
```

无显式响应；处理结果体现为 TDengine 中的写入。

### 4.3 校验失败行为（重要）

| 场景 | 行为 |
|---|---|
| `deviceLabel` 不存在 | 整条消息丢弃 |
| `propLabel` 不在 `propMap` | 该属性丢弃，不阻断其他属性 |
| `currentValue == null` | 该属性丢弃 |
| `timestamp == 上次` | 该属性丢弃 |
| `timestamp < 上次` 且 `storageMode = NO_STORAGE` | 不更新内存 |
| 解析失败（boolean 不匹配/数字解析异常等） | 该属性丢弃 |

---

## 5. 状态上报（STATUS_REPORT）

- 入参：`StatusReportMsg`（[StatusReportMsg.java](../iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/domain/model/message/StatusReportMsg.java)）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `deviceLabel` | string | 是 | |
| `devMsgType` | enum | 是 | `STATUS_REPORT` |
| `runningStatus` | enum | 是 | `ONLINE` / `OFFLINE` |
| `msgTimeStamp` | long | 是 | |

服务内部会自动转换为一条 `running_status` 属性上报落盘。

调用示例：

```json
{
  "deviceLabel": "A0",
  "devMsgType": "STATUS_REPORT",
  "msgTimeStamp": 1715180400000,
  "runningStatus": "ONLINE"
}
```

---

## 6. 内部消息（不建议外部直接构造）

- `DEVICE_CONFIG_TIMEOUT_CHECK`、`PROPERTY_SET_TIMEOUT_CHECK`：由内部 `Timer` 触发，外部无需调用。
- `DevConfigMsg`：由 `DevConfigListener` 内部生成入队，外部只需操作 `DevConfigCmd`。

---

## 7. 如需 REST 化的建议映射

当前没有 Controller，未来若要暴露 HTTP 接口，建议如下最小集（直接复用同一组消息对象作为 Body）：

| 方法 | 路径 | 说明 | Body |
|---|---|---|---|
| POST | `/api/v1/devices/config` | 批量配置/移除设备 | `DevConfigCmd` |
| POST | `/api/v1/devices/{devLabel}/properties/set` | 下发属性 | `PropSetMsg.propSetMap` |
| POST | `/api/v1/devices/{devLabel}/properties/set-reply` | 上报下发回执 | `{messageId,result}` |
| POST | `/api/v1/devices/{devLabel}/report` | 实时/批量上报 | `RealtimeReportMsg` |
| POST | `/api/v1/devices/{devLabel}/status` | 状态上报 | `StatusReportMsg` |
