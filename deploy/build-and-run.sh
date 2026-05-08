#!/usr/bin/env bash
# =============================================================================
# energy-management-backend  打包并安装 systemd 服务
# 前置：已执行 install-all.sh，且代码在 /opt/energy-management/source/
# 用法：sudo bash deploy/build-and-run.sh
# =============================================================================
set -euo pipefail

APP_HOME=/opt/energy-management
SRC_DIR="${APP_HOME}/source"
JAR_NAME=iot-data-handle-service-0.0.1-SNAPSHOT.jar
JAR_DST="${APP_HOME}/iot-data-handle-service.jar"

log()  { echo -e "\n\033[1;32m[BUILD]\033[0m $*"; }
fail() { echo -e "\033[1;31m[FAIL]\033[0m $*" >&2; exit 1; }

[ "$(id -u)" -eq 0 ] || fail "请用 root 或 sudo 运行"

[ -d "$SRC_DIR" ] || fail "代码目录不存在：$SRC_DIR"

cd "$SRC_DIR"

log "Maven 打包（跳过测试）"
sudo -u energyapp mvn -pl iot-data-handle-service -am clean package -DskipTests

JAR_BUILT="iot-data-handle-service/target/${JAR_NAME}"
[ -f "$JAR_BUILT" ] || fail "未找到产物：$JAR_BUILT"

install -o energyapp -g energyapp -m 0644 "$JAR_BUILT" "$JAR_DST"
log "已发布 jar 到 $JAR_DST"

log "复制生产配置文件"
install -o energyapp -g energyapp -m 0644 \
  "$SRC_DIR/deploy/application-prod.yml" \
  "$APP_HOME/application.yml"

log "安装 systemd 单元"
install -m 0644 "$SRC_DIR/deploy/iot-data-handle.service" \
  /etc/systemd/system/iot-data-handle.service
systemctl daemon-reload
systemctl enable iot-data-handle.service
systemctl restart iot-data-handle.service
sleep 3
systemctl status iot-data-handle.service --no-pager | head -20

log "查看实时日志：journalctl -u iot-data-handle -f"
