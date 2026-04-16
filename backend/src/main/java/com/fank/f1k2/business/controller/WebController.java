package com.fank.f1k2.business.controller;

import com.fank.f1k2.business.entity.UserPurchaseBehavior;
import com.fank.f1k2.business.service.IUserPurchaseBehaviorService;
import com.fank.f1k2.common.utils.R;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 统计分析 控制层
 *
 * @author FanK fan1ke2ke@gmail.com（悲伤的橘子树）
 */
@RestController
@RequestMapping("/business/web")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class WebController {

    private final IUserPurchaseBehaviorService userPurchaseBehaviorService;

    @GetMapping("/demographics")
    public R queryDemographicsStats() {
        return R.ok(userPurchaseBehaviorService.queryDemographicsStats());
    }


    @GetMapping("/regional")
    public R queryRegionalAnalysis() {
        return R.ok(userPurchaseBehaviorService.queryRegionalAnalysis());
    }

    @GetMapping("/category-brand")
    public R queryCategoryAndBrandAnalysis() {
        return R.ok(userPurchaseBehaviorService.queryCategoryAndBrandAnalysis());
    }

    @GetMapping("/after-sales")
    public R queryAfterSalesFunnel() {
        return R.ok(userPurchaseBehaviorService.queryAfterSalesFunnel());
    }
}
