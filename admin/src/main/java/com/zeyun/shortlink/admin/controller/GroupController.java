package com.zeyun.shortlink.admin.controller;

import com.zeyun.shortlink.admin.common.convention.result.Result;
import com.zeyun.shortlink.admin.common.convention.result.Results;
import com.zeyun.shortlink.admin.dto.req.GroupSaveReqDTO;
import com.zeyun.shortlink.admin.dto.resp.GroupQueryRespDTO;
import com.zeyun.shortlink.admin.service.GroupService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 短链接分组控制层
 */
@RestController
@RequiredArgsConstructor // 构造器注入
public class GroupController {
	private final GroupService groupService;

	/**
	 * 添加短链接分组
	 */
	@PutMapping("/api/short-link/v1/group")
	public Result<Void> saveGroup(@RequestBody GroupSaveReqDTO requestParam) {
		groupService.saveGroup(requestParam);
		return Results.success();
	}

	/**
	 * 查询短链接分组
	 */
	@GetMapping("/api/short-link/v1/group")
	public Result<List<GroupQueryRespDTO>> listGroup() {
		List<GroupQueryRespDTO> list = groupService.listGroup();
		return Results.success(list);
	}
}
