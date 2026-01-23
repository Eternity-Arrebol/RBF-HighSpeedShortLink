package com.zeyun.admin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeyun.admin.service.LinkAccessIpService;
import com.zeyun.model.dao.entity.LinkAccessIpDO;
import com.zeyun.model.dao.mapper.LinkAccessIpMapper;
import org.springframework.stereotype.Service;

@Service
public class LinkAccessIpServiceImpl
		extends ServiceImpl<LinkAccessIpMapper, LinkAccessIpDO>
		implements LinkAccessIpService {
}
