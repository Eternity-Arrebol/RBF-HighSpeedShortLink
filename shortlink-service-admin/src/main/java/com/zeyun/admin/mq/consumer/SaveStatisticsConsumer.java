package com.zeyun.admin.mq.consumer;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.zeyun.model.dao.entity.LinkAccessDO;
import com.zeyun.model.dao.entity.LinkDO;
import com.zeyun.model.dao.mapper.LinkAccessIpMapper;
import com.zeyun.model.dao.mapper.LinkMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import static com.zeyun.admin.mq.producer.SaveStatisticsProducer.TAG_SAVE;
import static com.zeyun.admin.mq.producer.SaveStatisticsProducer.TOPIC;

@Slf4j
@Component
@RequiredArgsConstructor
@RocketMQMessageListener(topic = TOPIC, selectorExpression = TAG_SAVE, consumerGroup = "short-link-stats-consumer")
public class SaveStatisticsConsumer implements RocketMQListener<String> {

	private static final DateTimeFormatter DAY_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
	private static final ZoneId ZONE_ID = ZoneId.of("Asia/Shanghai");

	private final LinkAccessIpMapper linkAccessIpMapper;
	private final LinkMapper linkMapper;
	private final StringRedisTemplate stringRedisTemplate;

	@Override
	public void onMessage(String message) {
		LinkAccessDO access = JSON.parseObject(message, LinkAccessDO.class);
		if (access == null || access.getFullShortUrl() == null || access.getFullShortUrl().isBlank()) {
			return;
		}

		try {
			linkAccessIpMapper.insert(access);
		} catch (Exception e) {
			log.error("消费统计消息写入访问记录失败，短链接: {}", access.getFullShortUrl(), e);
		}

		try {
			UpdateWrapper<LinkDO> updateWrapper = new UpdateWrapper<LinkDO>()
					.eq("full_short_url", access.getFullShortUrl())
					.setSql("click_num = click_num + 1");
			linkMapper.update(null, updateWrapper);
		} catch (Exception e) {
			log.error("消费统计消息更新点击量失败，短链接: {}", access.getFullShortUrl(), e);
		}
	}
}
