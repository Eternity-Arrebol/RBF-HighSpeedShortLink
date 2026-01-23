package com.zeyun.common.handler;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.util.Date;

@Slf4j
@Component
public class MyMetaObjectHandler implements MetaObjectHandler {
	@Override
	public void insertFill(MetaObject metaObject) {
		Date date = new Date();
		strictInsertFill(metaObject, "createTime", Date.class, date);
		strictInsertFill(metaObject, "updateTime", Date.class, date);
		strictInsertFill(metaObject, "delFlag", () -> 0, Integer.class);
	}

	@Override
	public void updateFill(MetaObject metaObject) {
		strictUpdateFill(metaObject, "updateTime", Date::new, Date.class);
	}

}
