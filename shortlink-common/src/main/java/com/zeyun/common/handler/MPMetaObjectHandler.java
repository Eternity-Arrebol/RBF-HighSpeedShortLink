package com.zeyun.common.handler;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
public class MPMetaObjectHandler implements MetaObjectHandler {
	@Override
	public void insertFill(MetaObject metaObject) {
		LocalDateTime now = LocalDateTime.now();
		this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, now);
		this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, now);
		this.strictInsertFill(metaObject, "delFlag", Integer.class, 0);
	}

	@Override
	public void updateFill(MetaObject metaObject) {
		LocalDateTime now = LocalDateTime.now();
		this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, now);
	}
}
