package com.zeyun.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeyun.model.dao.entity.LinkAccessDO;
import com.zeyun.model.dto.resp.StatsDashboardRespDTO;

public interface LinkAccessService extends IService<LinkAccessDO> {

	StatsDashboardRespDTO dashboard(String date, boolean refresh);
}
