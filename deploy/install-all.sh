#!/usr/bin/env bash
# =============================================================================
# energy-management-backend  Ubuntu 24.04 一键部署脚本
# 安装 JDK 21 + Maven + TDengine 3.x + EMQX 5.x
# 用法：sudo bash install-all.sh
# =============================================================================
set -euo pipefail

log()  { echo -e "\n\033[1;32m[INSTALL]\033[0m $*"; }
warn() { echo -e "\033[1;33m[WARN]\033[0m $*"; }
fail() { echo -e "\033[1;31m[FAIL]\033[0m $*" >&2; exit 1; }

[ "$(id -u)" -eq 0 ] || fail "请用 root 或 sudo 运行：sudo bash $0"

# 0. 系统升级
log "更新 apt 索引"
export DEBIAN_FRONTEND=noninteractive
apt-get update -y
apt-get install -y curl wget gnupg ca-certificates lsb-release software-properties-common ufw

# 1. JDK 21 (Temurin)
if java -version 2>&1 | grep -q "21\."; then
  log "JDK 21 已安装，跳过"
else
  log "安装 Temurin JDK 21"
  mkdir -p /etc/apt/keyrings
  wget -qO- https://packages.adoptium.net/artifactory/api/gpg/key/public \
    | gpg --dearmor -o /etc/apt/keyrings/adoptium.gpg
  echo "deb [signed-by=/etc/apt/keyrings/adoptium.gpg] https://packages.adoptium.net/artifactory/deb $(lsb_release -cs) main" \
    > /etc/apt/sources.list.d/adoptium.list
  apt-get update -y
  apt-get install -y temurin-21-jdk
fi
java -version

# 2. Maven
if command -v mvn >/dev/null 2>&1; then
  log "Maven 已安装：$(mvn -v | head -1)"
else
  log "安装 Maven"
  apt-get install -y maven
fi

# 3. TDengine 3.x（社区版）
if command -v taos >/dev/null 2>&1; then
  log "TDengine 已安装：$(taos -V 2>/dev/null | head -1 || echo unknown)"
else
  log "安装 TDengine 3.3 LTS"
  TD_VER="3.3.5.2"
  TD_PKG="TDengine-server-${TD_VER}-Linux-x64.deb"
  cd /tmp
  if [ ! -f "$TD_PKG" ]; then
    wget -q "https://www.taosdata.com/assets-download/3.0/${TD_PKG}" -O "$TD_PKG" \
      || fail "TDengine 下载失败，请检查网络或手动下载到 /tmp/${TD_PKG}"
  fi
  dpkg -i "$TD_PKG" || apt-get -f install -y
fi

log "启动 taosd 与 taosadapter"
systemctl enable --now taosd
systemctl enable --now taosadapter
sleep 3
systemctl status taosadapter --no-pager | head -10 || true

log "TDengine 健康检查（REST 6041）"
curl -fsSL -u root:taosdata "http://127.0.0.1:6041/rest/sql" -d "SHOW DATABASES" \
  | head -c 500 || warn "TDengine REST 6041 可能未就绪，请稍后再试"
echo

# 4. EMQX 5.x
if command -v emqx >/dev/null 2>&1; then
  log "EMQX 已安装：$(emqx version 2>/dev/null || echo unknown)"
else
  log "安装 EMQX 5.x"
  curl -fsSL https://repos.emqx.com/emqx.pub.gpg.key \
    | gpg --dearmor -o /usr/share/keyrings/emqx.gpg
  echo "deb [signed-by=/usr/share/keyrings/emqx.gpg] https://repos.emqx.com/emqx-ce/deb/ubuntu $(lsb_release -cs) stable" \
    > /etc/apt/sources.list.d/emqx.list
  apt-get update -y
  apt-get install -y emqx
fi

log "启动 EMQX"
systemctl enable --now emqx
sleep 3
systemctl status emqx --no-pager | head -10 || true

# 5. 创建运行用户与目录
if ! id energyapp >/dev/null 2>&1; then
  log "创建运行用户 energyapp"
  useradd -r -m -d /opt/energy-management -s /usr/sbin/nologin energyapp
fi
install -d -o energyapp -g energyapp /opt/energy-management
install -d -o energyapp -g energyapp /var/log/energy-management

# 6. UFW 防火墙建议（按需放开）
if command -v ufw >/dev/null 2>&1; then
  log "建议防火墙策略（不强制启用）"
  cat <<EOF
请按需执行：
  ufw allow 22/tcp        # SSH
  ufw allow 1883/tcp      # MQTT，仅在设备从外网连入时开放
  ufw allow 18083/tcp     # EMQX Dashboard，建议仅对管理 IP 放开
  # 不要开放 6030/6041（TDengine），保持仅本机
  ufw enable
EOF
fi

log "全部组件安装完毕。摘要："
echo "----------------------------------------"
java -version 2>&1 | sed 's/^/  /'
mvn -v | head -1 | sed 's/^/  /'
echo "  taosd:       $(systemctl is-active taosd)"
echo "  taosadapter: $(systemctl is-active taosadapter)"
echo "  emqx:        $(systemctl is-active emqx)"
echo "----------------------------------------"
echo "下一步：把代码放到 /opt/energy-management/source/，然后执行 deploy/build-and-run.sh"
