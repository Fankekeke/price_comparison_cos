package com.fank.f1k2.business.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fank.f1k2.business.entity.PriceDropAlerts;
import com.fank.f1k2.business.dao.PriceDropAlertsMapper;
import com.fank.f1k2.business.service.IPriceDropAlertsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;

/**
 * @author FanK fan1ke2ke@gmail.com（悲伤的橘子树）
 */
@Service
public class PriceDropAlertsServiceImpl extends ServiceImpl<PriceDropAlertsMapper, PriceDropAlerts> implements IPriceDropAlertsService {

    /**
     * 分页获取用户降价提醒设置表
     *
     * @param page      分页对象
     * @param queryFrom 用户降价提醒设置表
     * @return 结果
     */
    @Override
    public IPage<LinkedHashMap<String, Object>> queryPage(Page<PriceDropAlerts> page, PriceDropAlerts queryFrom) {
        return baseMapper.queryPage(page, queryFrom);
    }
}
