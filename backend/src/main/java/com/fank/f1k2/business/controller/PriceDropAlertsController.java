package com.fank.f1k2.business.controller;


import cn.hutool.core.date.DateUtil;
import com.fank.f1k2.common.utils.R;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fank.f1k2.business.entity.PriceDropAlerts;
import com.fank.f1k2.business.service.IPriceDropAlertsService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

import org.springframework.web.bind.annotation.RestController;

/**
 * 用户降价提醒设置表 控制层
 *
 * @author FanK fan1ke2ke@gmail.com（悲伤的橘子树）
 */
@RestController
@RequestMapping("/business/price-drop-alerts")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class PriceDropAlertsController {

    private final IPriceDropAlertsService bulletinInfoService;

    /**
     * 分页获取用户降价提醒设置表
     *
     * @param page      分页对象
     * @param queryFrom 用户降价提醒设置表
     * @return 结果
     */
    @GetMapping("/page")
    public R page(Page<PriceDropAlerts> page, PriceDropAlerts queryFrom) {
        return R.ok(bulletinInfoService.queryPage(page, queryFrom));
    }

    /**
     * 查询用户降价提醒设置表详情
     *
     * @param id 主键ID
     * @return 结果
     */
    @GetMapping("/{id}")
    public R detail(@PathVariable("id") Integer id) {
        return R.ok(bulletinInfoService.getById(id));
    }

    /**
     * 查询用户降价提醒设置表列表
     *
     * @return 结果
     */
    @GetMapping("/list")
    public R list() {
        return R.ok(bulletinInfoService.list());
    }

    /**
     * 新增用户降价提醒设置表
     *
     * @param addFrom 用户降价提醒设置表对象
     * @return 结果
     */
    @PostMapping
    public R save(PriceDropAlerts addFrom) {
        addFrom.setCreatedAt(DateUtil.formatDateTime(new Date()));
        return R.ok(bulletinInfoService.save(addFrom));
    }

    /**
     * 修改用户降价提醒设置表
     *
     * @param editFrom 用户降价提醒设置表对象
     * @return 结果
     */
    @PutMapping
    public R edit(PriceDropAlerts editFrom) {
        return R.ok(bulletinInfoService.updateById(editFrom));
    }

    /**
     * 删除用户降价提醒设置表
     *
     * @param ids 删除的主键ID
     * @return 结果
     */
    @DeleteMapping("/{ids}")
    public R deleteByIds(@PathVariable("ids") List<Integer> ids) {
        return R.ok(bulletinInfoService.removeByIds(ids));
    }

}
