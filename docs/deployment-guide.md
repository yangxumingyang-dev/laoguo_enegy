# 部署指南（Ubuntu 24.04，原生部署）

> 适用环境：京东云 Ubuntu 24.04，2 核 4G。
> 部署方式：原生安装（JDK 21 + Maven + TDengine 3.x + EMQX 5.x），应用以 systemd 守护。

## 0. 资源建议

| 模块 | 最低内存 | 备注 |
|---|---|---|
| OS（Ubuntu 24.04） | ~500 MB | |
| TDengine（taosd + taosadapter） | ~600 MB | 写入压力大时占用上升 |
| EMQX 5.x | ~300 MB | |
| JVM（应用） | 1.5 GB（`-Xmx1536m`） | systemd 单元已默认 |
| 自带 1000 设备压测 RunnerTest | **不要在 4G 机器上启用** | 见步骤 4 |

## 1. 上传代码

二选一：

- 本地打包上传（在 Windows PowerShell 执行）：

```powershell
cd d:\work\project\01_laoguo\energy-management-backend
tar.exe -cf energy-management-backend.tar --exclude=target --exclude=.idea --exclude=.git .
scp -P 22 energy-management-backend.tar root@<公网IP>:/tmp/
ssh root@<公网IP> "mkdir -p /opt/energy-management/source && tar -xf /tmp/energy-management-backend.tar -C /opt/energy-management/source && chown -R energyapp:energyapp /opt/energy-management/source"
```

- 服务器 git clone（如果代码已在某 Git 仓库）：

```bash
mkdir -p /opt/energy-management/source
git clone <repo-url> /opt/energy-management/source
chown -R energyapp:energyapp /opt/energy-management/source
```

## 2. 一键安装中间件

把 `deploy/install-all.sh` 上传到服务器（或者已经在 source 里），执行：

```bash
cd /opt/energy-management/source
sudo bash deploy/install-all.sh
```

执行结束会打印组件状态。预期：

```
  taosd:       active
  taosadapter: active
  emqx:        active
```

健康检查：

```bash
# TDengine REST
curl -u root:taosdata http://127.0.0.1:6041/rest/sql -d "SHOW DATABASES"

# EMQX
systemctl status emqx --no-pager
ss -tnlp | grep 1883
```

> EMQX Dashboard 默认账号 `admin / public`，访问 `http://<公网IP>:18083`，**首次登录会强制改密**。建议改完密码再开放安全组。

## 3. 安全组（京东云控制台）

| 端口 | 建议来源 | 说明 |
|---|---|---|
| 22 | 你公司/家里的固定 IP | SSH |
| 1883 | 设备网段或公网（按实际） | MQTT 接入 |
| 18083 | 仅管理 IP | EMQX Dashboard |
| 6030/6041 | **不要对公网开放** | TDengine 仅本机使用 |

## 4. 关闭 RunnerTest 压测（重要）

2C4G 机器**必须关掉**自带的 1000 设备自压测，否则启动 1 分钟内就会顶满。
具体方法见 [deploy/disable-runtest.patch](../deploy/disable-runtest.patch)，最简单做法：

编辑 `iot-data-handle-service/src/main/java/com/unicom/iotdatahandleservice/starter/runner/DeviceDataServiceRunner.java`，把
`runnerTest.runTest();` 这一行用 `//` 注释。

## 5. 编译并启动应用

```bash
cd /opt/energy-management/source
sudo bash deploy/build-and-run.sh
```

脚本会：

1. 用 Maven 在 `energyapp` 用户下打包（首次拉依赖较慢，预计 3-8 分钟）。
2. 把 jar 复制到 `/opt/energy-management/iot-data-handle-service.jar`。
3. 把 `deploy/application-prod.yml` 复制到 `/opt/energy-management/application.yml`。
4. 安装 systemd 单元 `iot-data-handle.service`，并启动。

启动后用以下命令观察：

```bash
systemctl status iot-data-handle --no-pager
journalctl -u iot-data-handle -f
tail -f /var/log/energy-management/app.log
```

## 6. 验证

应用启动 30 秒后：

```bash
# 应用进程存在
pgrep -af iot-data-handle-service.jar

# TDengine 已建库（默认库名见 application.yml 中 tsdb.database-name）
curl -u root:taosdata http://127.0.0.1:6041/rest/sql -d "SHOW DATABASES" | jq '.data'

# 自演练关闭后不会自动建表，需要外部下发 DEVICE_CONFIG 消息
# 详见 docs/message-api.md
```

## 7. 常见问题

| 现象 | 原因 / 处理 |
|---|---|
| `taosadapter` 起不来，端口 6041 不通 | 确认 `taosd` 已启动；执行 `systemctl restart taosadapter`；查 `journalctl -u taosadapter -e` |
| 应用日志 `Connection refused` 1883 | EMQX 未启动；`systemctl start emqx` |
| 应用 OOM 退出 | 检查是否未关 RunnerTest；或调小 `-Xmx`（systemd 单元里改） |
| 应用启动报 `Unsupported class file major version` | JDK 不是 21；`update-alternatives --config java` 切换 |
| Maven 拉依赖慢 | 配置阿里云镜像：`mkdir -p ~/.m2 && cat > ~/.m2/settings.xml <<EOF` ……加 aliyun mirror |
| EMQX Dashboard 18083 打不开 | 安全组未放；或 EMQX 未起完，等 30s |

## 8. 升级与回滚

升级：

```bash
cd /opt/energy-management/source
git pull        # 或重新上传代码
sudo bash deploy/build-and-run.sh
```

回滚：

```bash
# build-and-run.sh 每次会覆盖 jar，建议先做备份
cp /opt/energy-management/iot-data-handle-service.jar /opt/energy-management/iot-data-handle-service.jar.$(date +%F)
# 回滚时把旧 jar 复制回来并 systemctl restart
```

## 9. 我（Cursor）远程帮你部署需要的信息

把以下内容贴给我即可（建议用 SSH 私钥而非密码）：

```
IP:        <公网IP>
Port:      22
User:      root            # 京东云常见
私钥路径:   C:\Users\yxm\.ssh\jd_id_rsa     # 或者贴密码
```

我会从你本地 PowerShell 调 SSH 把上述步骤跑完，并把日志和健康检查结果反馈给你。
