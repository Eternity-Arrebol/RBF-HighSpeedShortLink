package com.zeyun.admin.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeyun.common.util.LinkUtil;
import com.zeyun.model.dao.entity.LinkDO;
import com.zeyun.model.dao.mapper.LinkMapper;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBloomFilter;
import org.redisson.api.RedissonClient;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static com.zeyun.common.constant.RedisKeyConstant.GOTO_SHORT_LINK_KEY;

@Slf4j
@Configuration
public class PostConstructConfig {

    @Resource
    private LinkMapper linkMapper;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private RedissonClient redissonClient;

    /**
     * 应用启动时初始化布隆过滤器和Redis缓存
     */
    @PostConstruct
    public void init() {
        log.info("开始初始化布隆过滤器和Redis缓存...");
        RBloomFilter<String> bloomFilter = redissonClient.getBloomFilter("shortUriRBloomFilter");
        bloomFilter.tryInit(10000000L, 0.001);

        long pageNum = 1;
        long pageSize = 10000;

        while (true) {
            // 删除的，过期的，未启用的短链接

            LambdaQueryWrapper<LinkDO> queryWrapper = Wrappers.lambdaQuery(LinkDO.class)
                    .eq(LinkDO::getEnableStatus, 0)
                    .and(w -> w.isNull(LinkDO::getValidDate).or().gt(LinkDO::getValidDate, new Date()));
            
            // 分页查询
            Page<LinkDO> page = new Page<>(pageNum, pageSize);
            Page<LinkDO> result = linkMapper.selectPage(page, queryWrapper);

            List<LinkDO> records = result.getRecords();
            if (records == null || records.isEmpty()) {
                break;
            }

            // 1. 初始化布隆过滤器
            for (LinkDO link : records) {
                bloomFilter.add(link.getFullShortUrl());
            }

            // 2. 批量初始化Redis缓存 (使用Pipeline提高性能)
            stringRedisTemplate.executePipelined((RedisCallback<Object>) connection -> {
                for (LinkDO link : records) {
                    String key = String.format(GOTO_SHORT_LINK_KEY, link.getFullShortUrl());
                    String value = link.getOriginUrl();
                    long expireTime = LinkUtil.getLinkCacheValidTime(link.getValidDate());
                    
                    byte[] keyBytes = key.getBytes();
                    byte[] valueBytes = value.getBytes();
                    
                    connection.setEx(keyBytes, TimeUnit.MILLISECONDS.toSeconds(expireTime), valueBytes);
                }
                return null;
            });

            log.info("已加载第 {} 页数据，本页 {} 条", pageNum, records.size());

            if (records.size() < pageSize) {
                break;
            }
            pageNum++;
        }
        log.info("布隆过滤器和Redis缓存初始化完成，共加载 {} 页数据", pageNum);
    }
}
