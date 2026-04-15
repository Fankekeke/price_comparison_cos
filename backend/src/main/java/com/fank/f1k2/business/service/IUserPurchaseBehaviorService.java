package com.fank.f1k2.business.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fank.f1k2.business.entity.UserPurchaseBehavior;
import com.baomidou.mybatisplus.extension.service.IService;
import org.apache.ibatis.annotations.Param;

import java.util.LinkedHashMap;

/**
 * @author FanK fan1ke2ke@gmail.com（悲伤的橘子树）
 */
public interface IUserPurchaseBehaviorService extends IService<UserPurchaseBehavior> {

    /**
     * 分页获取商品记录表
     *
     * @param page      分页对象
     * @param queryFrom 商品记录表
     * @return 结果
     */
    IPage<LinkedHashMap<String, Object>> queryPage(Page<UserPurchaseBehavior> page, UserPurchaseBehavior queryFrom);

    /**
     * 查询首页数据
     *
     * @return 结果
     */
    LinkedHashMap<String, Object> queryHomeData();

    /**
     * 查询人口统计学分布统计
     *
     * @return 结果
     */
    LinkedHashMap<String, Object> queryDemographicsStats();

    /**
     * 查询地域差异分析统计
     *
     * @return 结果
     */
    LinkedHashMap<String, Object> queryRegionalAnalysis();


    /**
     * 查询品类偏好与品牌贡献度分析
     *
     * @return 结果
     */
    LinkedHashMap<String, Object> queryCategoryAndBrandAnalysis();

    /**
     * 查询售后漏斗分析
     *
     * @return 结果
     */
    LinkedHashMap<String, Object> queryAfterSalesFunnel();
}
