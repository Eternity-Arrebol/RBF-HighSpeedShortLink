package com.zeyun.admin.config;

import jakarta.annotation.PostConstruct;
import org.redisson.api.RBloomFilter;
import org.redisson.api.RedissonClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 布隆过滤器配置
 */
@Configuration
public class RBloomFilterConfig {

    /**
     * 防止短链接创建查询数据库的布隆过滤器
     */
    @Bean
    public RBloomFilter<String> shortUrirBloomFilter(RedissonClient redissonClient) {
        RBloomFilter<String> cachePenetrationBloomFilter = redissonClient.getBloomFilter("shortUriCreateCachePenetrationBloomFilter");
        cachePenetrationBloomFilter.tryInit(10000000L, 0.001);
        return cachePenetrationBloomFilter;
    }

    /**
     * 应用启动时初始化布隆过滤器
     * 从数据库加载所有有效短链
     */
    @PostConstruct
    public void initBloomFilter() {
        // TODO: 分批从数据库加载所有有效短链到布隆过滤器
        // 注意：数据量大时要分页加载，避免OOM
    }
}
