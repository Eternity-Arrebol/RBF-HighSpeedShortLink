package com.zeyun.admin.config;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 统计线程池配置
 */
@Configuration
public class StatsExecutorConfig {
    
    @Bean("statsExecutor")
    public ThreadPoolExecutor statsExecutor() {
        return new ThreadPoolExecutor(
                4,                              // 核心线程数
                8,                              // 最大线程数
                60L,                            // 空闲线程存活时间
                TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(1000), // 任务队列
                new ThreadFactoryBuilder()
                        .setNameFormat("stats-pool-%d")
                        .build(),
                new ThreadPoolExecutor.CallerRunsPolicy() // 拒绝策略：调用者运行
        );
    }
}