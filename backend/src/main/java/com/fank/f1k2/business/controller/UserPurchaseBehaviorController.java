package com.fank.f1k2.business.controller;


import cn.hutool.core.date.DateUtil;
import com.fank.f1k2.common.utils.R;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fank.f1k2.business.entity.UserPurchaseBehavior;
import com.fank.f1k2.business.service.IUserPurchaseBehaviorService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

import org.springframework.web.bind.annotation.RestController;

/**
 * 商品记录表 控制层
 *
 * @author FanK fan1ke2ke@gmail.com（悲伤的橘子树）
 */
@RestController
@RequestMapping("/business/user-purchase-behavior")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class UserPurchaseBehaviorController {

    private final IUserPurchaseBehaviorService bulletinInfoService;

    /**
     * 分页获取商品记录表
     *
     * @param page      分页对象
     * @param queryFrom 商品记录表
     * @return 结果
     */
    @GetMapping("/page")
    public R page(Page<UserPurchaseBehavior> page, UserPurchaseBehavior queryFrom) {
        return R.ok(bulletinInfoService.queryPage(page, queryFrom));
    }

    /**
     * 查询首页数据
     *
     * @return 结果
     */
    @GetMapping("/queryHomeData")
    public R queryHomeData() {
        return R.ok(bulletinInfoService.queryHomeData());
    }

    /**
     * 查询商品记录表详情
     *
     * @param id 主键ID
     * @return 结果
     */
    @GetMapping("/{id}")
    public R detail(@PathVariable("id") Integer id) {
        return R.ok(bulletinInfoService.getById(id));
    }

    /**
     * 查询商品记录表列表
     *
     * @return 结果
     */
    @GetMapping("/list")
    public R list() {
        return R.ok(bulletinInfoService.list());
    }

    /**
     * 新增商品记录表
     *
     * @param addFrom 商品记录表对象
     * @return 结果
     */
    @PostMapping
    public R save(UserPurchaseBehavior addFrom) {
        addFrom.setPurchaseDate(DateUtil.formatDateTime(new Date()));
        return R.ok(bulletinInfoService.save(addFrom));
    }

    /**
     * 修改商品记录表
     *
     * @param editFrom 商品记录表对象
     * @return 结果
     */
    @PutMapping
    public R edit(UserPurchaseBehavior editFrom) {
        return R.ok(bulletinInfoService.updateById(editFrom));
    }

    /**
     * 删除商品记录表
     *
     * @param ids 删除的主键ID
     * @return 结果
     */
    @DeleteMapping("/{ids}")
    public R deleteByIds(@PathVariable("ids") List<Integer> ids) {
        return R.ok(bulletinInfoService.removeByIds(ids));
    }

}
