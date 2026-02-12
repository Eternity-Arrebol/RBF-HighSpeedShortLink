package com.zeyun.shortlink.project.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum ValiDateTypeEnum {
	/**
	 * 永久有效
	 */
	PERMANENT(0),
	/**
	 * 自定义有效期
	 */
	CUSTOM(1)
	;

	private final int type;

}
