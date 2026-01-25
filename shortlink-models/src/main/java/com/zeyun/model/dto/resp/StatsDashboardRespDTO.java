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
	 * 今日 PV
	 */
	private Long todayPv;

	/**
	 * 今日 UV
	 */
	private Long todayUv;

	/**
	 * 累计 PV
	 */
	private Long totalPv;

	/**
	 * 累计 UV
	 */
	private Long totalUv;

	/**
	 * 近 7 天趋势
	 */
	private List<StatsDayTrendRespDTO> last7Days;

	/**
	 * 访问时间段分布
	 */
	private List<StatsNameValueRespDTO> timeSlotDistribution;

	/**
	 * 访问设备分布
	 */
	private List<StatsNameValueRespDTO> deviceDistribution;

	/**
	 * Top 热门短链
	 */
	private List<StatsTopLinkRespDTO> topLinks;

	/**
	 * Top 10 IP 访问排名
	 */
	private List<StatsNameValueRespDTO> topIps;
}
