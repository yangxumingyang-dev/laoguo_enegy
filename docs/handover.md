# 部署交付说明（111.228.6.97 - 京东云 Ubuntu 24.04）

部署时间：2026-05-08
机器：2C / 4G / 60G / 京东云 / Ubuntu 24.04.2 LTS

---

## 1. 当前服务全景

| 组件 | 版本 | 监听 | 启动 | 内存 |
|---|---|---|---|---|
| JDK | Temurin 21.0.11 | - | - | - |
| Maven | 3.8.7 | - | - | - |
| TDengine `taosd` | 3.3.6.0 | 6030 (内部) | systemd | ~150 MB |
| TDengine `taosadapter` | 3.3.6.0 | 6041 (REST) / 6030 | systemd | ~40 MB |
| Mosquitto | apt 默认 | 127.0.0.1:1883 | systemd | ~10 MB |
| iot-data-handle | 0.0.1-SNAPSHOT | 无 web 端口 | systemd | ~225 MB（实测） |
| 系统 swap | 2G | - | - | - |

四个服务在系统层都已 `enable`，开机自启。

> **没装 EMQX**：京东云内网 DNS 无法解析 `repos.emqx.com`。改用 Mosquitto，对当前代码完全够用。如果以后必须用 EMQX，需在京东云控制台允许域名/或换私有镜像。

---

## 2. 关键路径

```
/opt/energy-management/
├── iot-data-handle-service.jar       # 运行中的 jar（32 MB）
├── application.yml                   # 外部配置（被 spring.config.import 加载）
├── .m2/                              # energyapp 用户的 Maven 仓库（缓存依赖）
└── source/                           # 源码（可重新构建）
    ├── pom.xml
    ├── dependency-management/pom.xml
    ├── iot-data-handle-service/
    │   └── target/iot-data-handle-service-0.0.1-SNAPSHOT.jar
    └── deploy/                       # 部署脚本

/etc/systemd/system/iot-data-handle.service   # systemd 单元
/var/log/energy-management/app.log            # 应用 stdout
/var/log/energy-management/app.err.log        # 应用 stderr
/var/log/install-all.log                      # 一键安装日志（已完成）
/var/log/mvn-build.log                        # Maven 构建日志
/var/log/td-upgrade.log                       # TDengine 升级日志
```

应用以非登录用户 `energyapp` 运行。

---

## 3. 常用运维命令

```bash
# 启停 / 状态 / 自启
systemctl status iot-data-handle
systemctl restart iot-data-handle
systemctl stop iot-data-handle
systemctl start iot-data-handle
systemctl disable iot-data-handle    # 关闭开机自启
systemctl enable  iot-data-handle    # 打开开机自启

# 实时日志
tail -f /var/log/energy-management/app.log
tail -f /var/log/energy-management/app.err.log
journalctl -u iot-data-handle -f

# TDengine
systemctl status taosd taosadapter
taos                                              # 命令行客户端
curl -u root:taosdata -d 'show databases' http://127.0.0.1:6041/rest/sql

# MQTT broker
systemctl status mosquitto
mosquitto_pub -h 127.0.0.1 -t test/topic -m '{"x":1}'

# 重新打包并部署
cd /opt/energy-management/source
sudo -u energyapp -H bash -c '
  cd /opt/energy-management/source
  export HOME=/opt/energy-management
  set -e
  mvn -f dependency-management/pom.xml install -DskipTests -B
  mvn -f pom.xml clean install -DskipTests -B
'
install -o energyapp -g energyapp -m 0644 \
  /opt/energy-management/source/iot-data-handle-service/target/iot-data-handle-service-0.0.1-SNAPSHOT.jar \
  /opt/energy-management/iot-data-handle-service.jar
systemctl restart iot-data-handle
```

---

## 4. 实际部署中改动过的文件（已留在服务器源码里）

| 文件 | 改动 |
|---|---|
| `iot-data-handle-service/src/main/java/.../starter/runner/DeviceDataServiceRunner.java` | 注释了 `runnerTest.runTest()` 行，关闭内置压测，避免 OOM |
| `iot-data-handle-service/pom.xml` | `<relativePath/>` → `<relativePath>../pom.xml</relativePath>`，修复多模块构建 |
| `dependency-management/pom.xml` | 增加 `<paho.version>1.2.5</paho.version>` 与对应 dependency；删除错写为 spring-boot 版本的 `spring-integration-mqtt` 显式声明 |
| `/opt/energy-management/application.yml` | 改自 `deploy/application-prod.yml`，但因下面第 6 节"代码缺陷"，部分键不会被读取 |
| `/etc/systemd/system/iot-data-handle.service` | `--spring.config.additional-location` → `--spring.config.import=optional:file:...` |

> 这些改动建议合并回 git 主干，否则每次重新拉源码都要再改一遍。

---

## 5. 安全 / 现状提示（必读）

1. **强烈建议立刻改 root 密码**：`passwd root`，并在京东云控制台关闭 root 密码登录、改用 SSH 密钥。
2. TDengine 默认账号 `root/taosdata` 仍是默认值。如果开放对外访问，必须改：`taos` → `ALTER USER root PASS 'NewStrongPwd!';`
3. Mosquitto 默认监听 127.0.0.1:1883，**只监听 localhost，对外不开放**。需要外部 broker 时改 `/etc/mosquitto/mosquitto.conf` 并设置鉴权。
4. UFW / 安全组目前对 6041、1883 的策略：6041 只监听 0.0.0.0 但服务器侧不一定开通，建议京东云安全组也只放 22 端口给可信源。
5. `/var/log/energy-management/` 没有日志轮转，长时间不清会撑满 / 占内存。建议加 logrotate（每天压缩、保留 14 天）：
   ```
   sudo tee /etc/logrotate.d/iot-data-handle <<EOF
   /var/log/energy-management/*.log {
       daily
       rotate 14
       compress
       missingok
       notifempty
       copytruncate
   }
   EOF
   ```

---

## 6. 项目本身待修的几个 Bug（不影响当前运行，但影响外部配置）

1. **`TSDBConfig.java` 中 `@Value` 全部硬编码**：
   ```java
   @Value("127.0.0.1") private String host;
   @Value("demo") private String tdDbName;
   ...
   ```
   应改为：
   ```java
   @Value("${tsdb.host:127.0.0.1}") private String host;
   @Value("${tsdb.database-name:demo}") private String tdDbName;
   ...
   ```
   否则 `application.yml` 里 `tsdb.*` 一律不生效（当前 demo 库恰好就是默认值，所以"看起来"没问题）。
2. **`dependency-management/pom.xml` 缺 `<paho.version>` 且 `spring-integration-mqtt` 用了错的版本号**（已修，建议 commit）。
3. **`iot-data-handle-service/pom.xml` 的 `<relativePath/>`** 应该是 `<relativePath>../pom.xml</relativePath>`，否则在没装 parent 的环境下无法 build（已修，建议 commit）。
4. **`RunnerTest`** 在生产部署里必须关掉，已注释；可以考虑用 Spring profile 隔离（`@Profile("dev")`）替代手工注释。

---

## 7. 本地 Windows 一些便捷脚本（已生成）

位置：`deploy/local/`

| 脚本 | 作用 |
|---|---|
| `rssh.cmd <remote-cmd>` | 在服务器执行命令（已写死指纹和密码，仅本地用） |
| `rscp-up.cmd <local> <remote>` | 上传文件 |
| `install-service.sh` | 远端：装 systemd 服务并 enable |
| `upgrade-tdengine.sh` | 远端：升级 TDengine 到 3.3.6.0 |

> 这些脚本里有明文密码 `Lsxw8888`，**改密码后请同步替换**，或改成密钥登录后删掉。

---

## 8. 验证清单（可以随时复查）

```bash
# 应用 4 项都 active
systemctl is-active iot-data-handle taosd taosadapter mosquitto

# TDengine 能查
curl -s -u root:taosdata -d 'show databases' http://127.0.0.1:6041/rest/sql

# 应用与 mosquitto 已建 TCP
ss -tnp | grep 1883

# 内存使用
ps -o pid,rss,cmd -p $(systemctl show -p MainPID --value iot-data-handle)
free -m

# 最近日志没 ERROR
grep -i error /var/log/energy-management/app.log | tail -20
```
