package com.zeyun.shortlink.project.service;


/**
 * URL标题 接口层
 */
public interface UrlTitleService {

	/**
	 * 获取URL标题
	 *
	 * @param url 网站URL
	 * @return 标题
	 */
	String getTitleByUrl(String url);
}
