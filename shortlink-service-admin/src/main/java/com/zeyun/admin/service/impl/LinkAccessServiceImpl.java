package com.zeyun.admin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeyun.admin.service.LinkAccessService;
import com.zeyun.model.dao.entity.LinkAccessDO;
import com.zeyun.model.dao.mapper.LinkAccessIpMapper;
import org.springframework.stereotype.Service;

@Service
public class LinkAccessServiceImpl
		extends ServiceImpl<LinkAccessIpMapper, LinkAccessDO>
		implements LinkAccessService {
}
