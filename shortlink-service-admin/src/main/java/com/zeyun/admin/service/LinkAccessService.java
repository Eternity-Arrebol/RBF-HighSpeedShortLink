package com.zeyun.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeyun.model.dao.entity.LinkAccessDO;
import com.zeyun.model.dto.resp.StatsDashboardRespDTO;
import com.zeyun.model.dto.resp.StatsTodayChartsRespDTO;

public interface LinkAccessService extends IService<LinkAccessDO> {

	StatsDashboardRespDTO dashboard(boolean refresh);

	StatsTodayChartsRespDTO todayCharts(String date, boolean refresh);
}
