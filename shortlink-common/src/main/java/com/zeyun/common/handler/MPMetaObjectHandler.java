package com.zeyun.common.handler;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.util.Date;

@Slf4j
@Component
public class MPMetaObjectHandler implements MetaObjectHandler {
	@Override
	public void insertFill(MetaObject metaObject) {
		Date date = new Date();
		this.strictInsertFill(metaObject, "createTime", Date.class, date);
		this.strictInsertFill(metaObject, "updateTime", Date.class, date);
		this.strictInsertFill(metaObject, "delFlag", Integer.class, 0);
	}

	@Override
	public void updateFill(MetaObject metaObject) {
		this.strictInsertFill(metaObject, "updateTime", Date.class, new Date());
	}
}
