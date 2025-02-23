package com.zeyun.shortlink.admin.remote;

import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zeyun.shortlink.admin.common.convention.result.Result;
import com.zeyun.shortlink.admin.dto.resp.LinkGroupCountQueryRespDTO;
import com.zeyun.shortlink.admin.remote.dto.req.LinkCreateReqDTO;
import com.zeyun.shortlink.admin.remote.dto.req.LinkPageReqDTO;
import com.zeyun.shortlink.admin.remote.dto.resp.LinkCreateRespDTO;
import com.zeyun.shortlink.admin.remote.dto.resp.LinkPageRespDTO;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public interface LinkRemoteService {
	/**
	 * 修改短链接
	 *
	 * @param requestParam 修改短链接请求参数
	 */
	// @PostMapping("/api/short-link/v1/update")
	// void updateShortLink(@RequestBody LinkUpdateReqDTO requestParam);

	/**
	 * 创建短链接
	 *
	 * @param requestParam 分页短链接请求参数
	 * @return 短链接创建响应
	 */
	default Result<LinkCreateRespDTO> createShortLink(LinkCreateReqDTO requestParam) {
		String resultBodyStr = HttpUtil.post("http://127.0.0.1:8001/api/short-link/v1/create",
				JSON.toJSONString(requestParam));
		return JSON.parseObject(resultBodyStr, new TypeReference<Result<LinkCreateRespDTO>>() {
		});
	}

	/**
	 * 分页查询短链接
	 *
	 * @param requestParam 请求参数
	 * @return 分页响应
	 */
	default Result<IPage<LinkPageRespDTO>> pageShortLink(LinkPageReqDTO requestParam) {
		Map<String, Object> requestMap = new HashMap<>();
		requestMap.put("gid", requestParam.getGid());
		requestMap.put("current", requestParam.getCurrent());
		requestMap.put("size", requestParam.getSize());

		String resultPageStr = HttpUtil.get("http://127.0.0.1:8001/api/short-link/v1/page", requestMap);
		return JSON.parseObject(resultPageStr, new TypeReference<Result<IPage<LinkPageRespDTO>>>() {
		});
	}

	/**
	 * 查询分组短链接数量
	 *
	 * @param requestParam 查询分组短链接数量请求参数
	 * @return 查询分组短链接数量响应
	 */
	default Result<List<LinkGroupCountQueryRespDTO>> listGroupLinkCount(List<String> requestParam) {
		Map<String, Object> requestMap = new HashMap<>();
		requestMap.put("requestParam", requestParam);
		String resultPageStr = HttpUtil.get("http://127.0.0.1:8001/api/short-link/v1/count", requestMap);
		return JSON.parseObject(resultPageStr, new TypeReference<Result<List<LinkGroupCountQueryRespDTO>>>() {
		});
	}

	/**
	 * 获取URL标题
	 *
	 * @param url 网站URL
	 * @return 标题
	 */
	default Result<String> getUrlTitle(@RequestParam("url") String url) {
		String resultStr = HttpUtil.get("http://127.0.0.1:8001/api/short-link/v1/title?url=" + url);
		return JSON.parseObject(resultStr, new TypeReference<>() {
		});
	}


}