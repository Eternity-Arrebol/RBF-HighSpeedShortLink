package com.zeyun.admin.mq.producer;

import com.alibaba.fastjson2.JSON;
import com.zeyun.model.dto.DelayUpdateDbDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.producer.SendCallback;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.common.message.Message;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Slf4j
@Component
@RequiredArgsConstructor
public class DelayUpdateProducer {
	public static final String TOPIC = "short-link-expire-topic";

	private final RocketMQTemplate rocketMQTemplate;

	public void sendDelayUpdateDB(DelayUpdateDbDTO dto, Long deliverTimeMs) {
		Message message = new Message(
				TOPIC,
				JSON.toJSONBytes(dto)
		);
		LocalDateTime time = LocalDateTime.ofInstant(
				Instant.ofEpochMilli(deliverTimeMs),
				ZoneId.systemDefault()
		);
		log.info("生产者收到消息:{},过期时间={}", dto.getFullShortUrl(), time);
		message.setDeliverTimeMs(deliverTimeMs); // 绝对时间消费
		// message.setDelayTimeMs(delayTime); // 时间转换level消费
		try {
			rocketMQTemplate.getProducer().send(message, new SendCallback() {
				@Override
				public void onSuccess(SendResult sendResult) {

				}

				@Override
				public void onException(Throwable e) {
					log.error("发送延迟消息失败: {}", e.getMessage());
				}
			});
			log.info("发送延迟消息成功: {}", dto.getFullShortUrl());
		} catch (Exception e) {
			log.error("发送延迟消息失败: {}", e.getMessage());
		}

	}
}
