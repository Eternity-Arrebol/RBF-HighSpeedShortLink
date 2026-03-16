package com.zeyun.admin.controller;

import com.zeyun.admin.service.LinkAccessService;
import com.zeyun.common.result.R;
import com.zeyun.model.dto.resp.StatsDashboardRespDTO;
import com.zeyun.model.dto.resp.StatsTodayChartsRespDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 数据统计层
 */
@RestController
@RequiredArgsConstructor
public class StatsController {
	private final LinkAccessService linkAccessService;

	/**
	 * 数据统计面板
	 */
	@GetMapping("/api/short-link/v1/stats/dashboard")
	public R<StatsDashboardRespDTO> dashboard(
			@RequestParam(value = "refresh", required = false, defaultValue = "false") boolean refresh
	) {
		return R.success(linkAccessService.dashboard(refresh));
	}

	/**
	 * 今日数据统计
	 */
	@GetMapping("/api/short-link/v1/stats/charts/today")
	public R<StatsTodayChartsRespDTO> todayCharts(
			@RequestParam(value = "date", required = false) String date,
			@RequestParam(value = "refresh", required = false, defaultValue = "false") boolean refresh
	) {
		return R.success(linkAccessService.todayCharts(date, refresh));
	}
}
