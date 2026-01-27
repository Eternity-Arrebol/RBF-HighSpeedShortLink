package com.zeyun.model.dto.resp;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class StatsTodayChartsRespDTO {
	private String date;

	private List<StatsNameValueRespDTO> topIps;

	private List<StatsNameValueRespDTO> deviceDistribution;

	private List<StatsNameValueRespDTO> timeSlotDistribution;
}
