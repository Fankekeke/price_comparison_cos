package com.fank.f1k2.business.dao;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fank.f1k2.business.entity.PriceDropAlerts;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.LinkedHashMap;

/**
 * @author FanK fan1ke2ke@gmail.com（悲伤的橘子树）
 */
public interface PriceDropAlertsMapper extends BaseMapper<PriceDropAlerts> {

    /**
     * 分页获取用户降价提醒设置表
     *
     * @param page      分页对象
     * @param queryFrom 用户降价提醒设置表
     * @return 结果
     */
    IPage<LinkedHashMap<String, Object>> queryPage(Page<PriceDropAlerts> page, @Param("queryFrom") PriceDropAlerts queryFrom);
}
