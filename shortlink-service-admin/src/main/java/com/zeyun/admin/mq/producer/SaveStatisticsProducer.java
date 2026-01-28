package com.zeyun.admin.mq.producer;

import com.alibaba.fastjson2.JSON;
import lombok.RequiredArgsConstructor;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class SaveStatisticsProducer {

	public static final String TOPIC = "short-link-stats";
	public static final String TAG_SAVE = "save";

	private final RocketMQTemplate rocketMQTemplate;

	public void sendRedirectStatisticAsync(Object payload) {
		String body = JSON.toJSONString(payload);
		Message<byte[]> message = MessageBuilder.withPayload(body.getBytes(StandardCharsets.UTF_8)).build();
		rocketMQTemplate.sendOneWay(TOPIC + ":" + TAG_SAVE, message);
	}
}
