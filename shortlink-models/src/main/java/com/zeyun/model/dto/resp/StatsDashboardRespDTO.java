package com.zeyun.model.dto.resp;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class StatsDashboardRespDTO {
	/**
	 * 日期（yyyy-MM-dd）
	 */
	private String date;

	/**
	 * 累计短链数
	 */
	private Long totalLinks;

	/**
	 * 累计 PV
	 */
	private Long totalPv;

	/**
	 * 累计 UV
	 */
	private Long totalUv;

	/**
	 * 近 7 天访问趋势
	 */
	private List<StatsDayTrendRespDTO> last7Days;

	/**
	 * Top 10 IP
	 */
	private List<StatsNameValueRespDTO> topIps;

	/**
	 * 访问设备分布
	 */
	private List<StatsNameValueRespDTO> deviceDistribution;

	/**
	 * Top 热门短链
	 */
	private List<StatsTopLinkRespDTO> topLinks;

	/**
	 * 访问时间段分布
	 */
	private List<StatsNameValueRespDTO> timeSlotDistribution;
}
