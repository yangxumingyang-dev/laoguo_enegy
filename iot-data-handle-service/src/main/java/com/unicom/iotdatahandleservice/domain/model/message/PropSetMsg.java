package com.unicom.iotdatahandleservice.domain.model.message;

import cn.hutool.json.JSONUtil;
import com.unicom.iotdatahandleservice.domain.model.device.PropUnit;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.util.*;

/**
 * 属性下发消息
 *
 * @author GuoHuixu
 */
@Slf4j
@Getter
@Setter
public class PropSetMsg extends DevMsg {

    /** 属性设置字典 */
    private Map<String, Object> propSetMap = new HashMap<>();

    /** 下发消息判定时间 */
    private Date time = new Date(System.currentTimeMillis() + 3000);;

    /** 下发消息判定定时器 */
    private Timer timer = new Timer();

    /** 属性设置结果字典，无多线程并发操作情况 */
    private Map<String, SetResult> propSetResultMap = new HashMap<>();

    /** 待下发属性元组，无多线程并发操作情况 */
    private Set<PropUnit> SendingPropUnits = new HashSet<>();

    /** 检查完成标志位 */
    private boolean checkFinished = false;

    public void propSetFinishedCheck(boolean finalCheck) {
        if (checkFinished) {
            return;
        }
        if (this.getSendingPropUnits() != null && this.getSendingPropUnits().isEmpty()) {
            if (this.timer != null) {
                this.getTimer().cancel();
                this.timer = null;
            }
            System.out.println("PropSetMsg sent successfully: " + super.getDevEntity().getPropSetMsg().getPropSetResultMap());
            log.info("<PropSetMsg> PropSetMsg sent successfully: {}", JSONUtil.toJsonStr(super.getDevEntity().getPropSetMsg().getPropSetResultMap()));
            //返回发送成功消息
            this.checkFinished = true;
            return;
        }
        if (finalCheck) {
            //返回发送失败消息
            if (super.getDevEntity().getPropSetMsg() != null) {
                System.out.println("PropSetMsg sending timeout: " + super.getDevEntity().getPropSetMsg().getPropSetResultMap());
                log.info("<PropSetMsg> PropSetMsg sending timeout: {}", JSONUtil.toJsonStr(super.getDevEntity().getPropSetMsg().getPropSetResultMap()));
                super.getDevEntity().getPropSetMsg().getSendingPropUnits().forEach(propUnit -> propUnit.setPropSet(null));
                super.getDevEntity().setPropSetMsg(null);
                this.checkFinished = true;
            }
        }
    }

    @Getter
    public enum SetResult {
        SEND_SUCCESS,
        SEND_TIMEOUT,
        NONE_EXIST,
        WRONG_VALUE
    }
}
