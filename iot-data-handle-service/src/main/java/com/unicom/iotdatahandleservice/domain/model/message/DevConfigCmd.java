package com.unicom.iotdatahandleservice.domain.model.message;

import cn.hutool.json.JSONUtil;
import com.unicom.iotdatahandleservice.domain.model.config.DevConfig;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.util.*;

/**
 * 设备配置实体
 *
 * @author GuoHuixu
 */
@Slf4j
@Getter
@Setter
public class DevConfigCmd {

    /** 添加或更新设备处理实体集合 */
    private List<DevConfig> putDevConfigs = new ArrayList<>();

    /** 删除的设备名称集合 */
    private List<String> removeDevLabels = new ArrayList<>();

    /** 更新判定时间 */
    private Date time = new Date(System.currentTimeMillis() + 2000);

    /** 预更新判定定时器 */
    private Timer timer = new Timer();

    /** 属性设置结果字典 */
    private Map<String, ConfigResult> devConfigResultMap = new HashMap<>();

    /** 待处理消息元组，元组元素数为0时，表示已全部处理完成 */
    private Set<String> handlingDevConfigs = new HashSet<>();

    /** 处理完成标志位 */
    private boolean checkFinished = false;

    /**
     * 检查是否完成
     * @return true-完成；false-未完成。
     */
    public void updateFinishedCheck(boolean finalCheck) {
        synchronized (this) {
            if (checkFinished) {
                return;
            }
            if (this.getHandlingDevConfigs().isEmpty()) {
                if (this.timer != null) {
                    this.getTimer().cancel();
                    this.timer = null;
                }
                System.out.println("DevConfigMsg sent successfully: " + this.getDevConfigResultMap());
                log.info("<DevConfigCmd> DevConfigMsg sent successfully: {}", JSONUtil.toJsonStr(this.getDevConfigResultMap()));
                //返回发送成功消息
                this.checkFinished = true;
            } else if (finalCheck) {
                System.out.println("DevConfigMsg sending timeout: " + this.getDevConfigResultMap());
                log.info("<DevConfigCmd> DevConfigMsg sending timeout: {}", JSONUtil.toJsonStr(this.getDevConfigResultMap()));
                //返回发送失败消息
                this.checkFinished = true;
            }
        }
    }

    @Getter
    public enum ConfigResult {
        CONFIG_SUCCESS,
        CONFIG_TIMEOUT,
        NONE_PARAMETERS
    }

}
