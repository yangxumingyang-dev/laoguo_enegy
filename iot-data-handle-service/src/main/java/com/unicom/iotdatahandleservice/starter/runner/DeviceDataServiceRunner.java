package com.unicom.iotdatahandleservice.starter.runner;

import jakarta.annotation.Resource;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * 主循环
 *
 * @author GuoHuixu
 */
@Component
public class DeviceDataServiceRunner implements ApplicationRunner {

    @Resource
    RunnerTest runnerTest;

    @Override
    public void run(ApplicationArguments args) throws InterruptedException {

        runnerTest.runTest();
    }
}