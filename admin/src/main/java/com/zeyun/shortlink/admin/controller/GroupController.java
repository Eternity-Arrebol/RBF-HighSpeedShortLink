package com.zeyun.shortlink.admin.controller;

import com.zeyun.shortlink.admin.common.convention.result.Result;
import com.zeyun.shortlink.admin.common.convention.result.Results;
import com.zeyun.shortlink.admin.dto.req.GroupSaveReqDTO;
import com.zeyun.shortlink.admin.dto.req.GroupSortReqDTO;
import com.zeyun.shortlink.admin.dto.req.GroupUpdateReqDTO;
import com.zeyun.shortlink.admin.dto.resp.GroupQueryRespDTO;
import com.zeyun.shortlink.admin.service.GroupService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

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
	@PostMapping("/api/short-link/admin/v1/group")
	public Result<Void> saveGroup(@RequestBody GroupSaveReqDTO requestParam) {
		groupService.saveGroup(requestParam);
		return Results.success();
	}

	/**
	 * 查询短链接分组
	 */
	@GetMapping("/api/short-link/admin/v1/group")
	public Result<List<GroupQueryRespDTO>> listGroup() {
		List<GroupQueryRespDTO> list = groupService.listGroup();
		return Results.success(list);
	}

	/**
	 * 修改短链接分组
	 */
	@PutMapping("/api/short-link/admin/v1/group")
	public Result<Void> updateGroup(@RequestBody GroupUpdateReqDTO requestParam) {
		groupService.updateGroup(requestParam);
		return Results.success();
	}

	/**
	 * 删除短链接分组
	 */
	@DeleteMapping("/api/short-link/admin/v1/group")
	public Result<Void> deleteGroup(@RequestParam String gid) {
		groupService.deleteGroup(gid);
		return Results.success();
	}

	/**
	 * 对短链接分组排序
	 */
	@PostMapping("/api/short-link/admin/v1/group/sort")
	public Result<Void> sortGroup(@RequestBody List<GroupSortReqDTO> requestParam) {
		groupService.sortGroup(requestParam);
		return Results.success();
	}
}
