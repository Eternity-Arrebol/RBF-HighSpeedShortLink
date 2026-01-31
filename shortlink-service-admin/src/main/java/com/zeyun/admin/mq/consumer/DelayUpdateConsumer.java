package com.zeyun.admin.mq.consumer;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.zeyun.admin.mq.producer.DelayUpdateProducer;
import com.zeyun.admin.service.LinkService;
import com.zeyun.model.dao.entity.LinkDO;
import com.zeyun.model.dto.DelayUpdateDbDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

import static com.zeyun.common.constant.RedisKeyConstant.GOTO_SHORT_LINK_KEY;

@Slf4j
@Component
@RequiredArgsConstructor
@RocketMQMessageListener(
		topic = DelayUpdateProducer.TOPIC,
		consumerGroup = DelayUpdateProducer.TOPIC + "-consumer"
)
public class DelayUpdateConsumer implements RocketMQListener<String> {

	private final LinkService linkService;
	private final StringRedisTemplate stringRedisTemplate;

	@Override
	public void onMessage(String str) {
		DelayUpdateDbDTO dto = JSON.parseObject(str, DelayUpdateDbDTO.class);
		log.info("收到延迟更新消息: {},过期时间：{}", dto.getFullShortUrl(), dto.getValidDate());
		if (dto == null || dto.getFullShortUrl() == null || dto.getFullShortUrl().isBlank()) {
			return;
		}
		LambdaUpdateWrapper<LinkDO> updateWrapper = new LambdaUpdateWrapper<LinkDO>()
				.eq(LinkDO::getId, dto.getId())
				.eq(LinkDO::getVersion, dto.getVersion())
				.eq(LinkDO::getEnableStatus, 0)
				.eq(LinkDO::getValidDateType, 1)
				.le(LinkDO::getValidDate, LocalDateTime.now().plusMinutes(5));

		LinkDO updateDO = LinkDO.builder().build();
		updateDO.setEnableStatus(2);
		updateDO.setVersion(0);

		boolean success = linkService.update(updateDO, updateWrapper);

		if (!success) return; // 幂等保证

		stringRedisTemplate.delete(String.format(GOTO_SHORT_LINK_KEY, dto.getFullShortUrl()));

		log.info("短链已过期 id={}", dto.getId());
	}

}
