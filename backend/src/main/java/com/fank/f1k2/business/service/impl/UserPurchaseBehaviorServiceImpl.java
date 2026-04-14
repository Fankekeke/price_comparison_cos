package com.fank.f1k2.business.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fank.f1k2.business.entity.UserPurchaseBehavior;
import com.fank.f1k2.business.dao.UserPurchaseBehaviorMapper;
import com.fank.f1k2.business.service.IUserPurchaseBehaviorService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author FanK fan1ke2ke@gmail.com（悲伤的橘子树）
 */
@Service
public class UserPurchaseBehaviorServiceImpl extends ServiceImpl<UserPurchaseBehaviorMapper, UserPurchaseBehavior> implements IUserPurchaseBehaviorService {

    /**
     * 分页获取商品记录表
     *
     * @param page      分页对象
     * @param queryFrom 商品记录表
     * @return 结果
     */
    @Override
    public IPage<LinkedHashMap<String, Object>> queryPage(Page<UserPurchaseBehavior> page, UserPurchaseBehavior queryFrom) {
        return baseMapper.queryPage(page, queryFrom);
    }

    /**
     * 查询首页数据
     *
     * @return 结果
     */
    @Override
    public LinkedHashMap<String, Object> queryHomeData() {
        List<UserPurchaseBehavior> list = this.list();

        if (list == null || list.isEmpty()) {
            return new LinkedHashMap<>();
        }

        LinkedHashMap<String, Object> result = new LinkedHashMap<>();

        result.put("marketAndSales", calculateMarketAndSales(list));
        result.put("customerInsights", analyzeCustomerInsights(list));
        result.put("marketingAndRetention", analyzeMarketingAndRetention(list));
        result.put("operationsAndQuality", monitorOperationsAndQuality(list));

        return result;
    }

    private LinkedHashMap<String, Object> calculateMarketAndSales(List<UserPurchaseBehavior> list) {
        LinkedHashMap<String, Object> data = new LinkedHashMap<>();

        long totalOrders = list.size();

        BigDecimal totalGMV = list.stream()
                .map(item -> item.getTotalAmount() != null ? item.getTotalAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        data.put("gmv", totalGMV.setScale(2, RoundingMode.HALF_UP));

        BigDecimal averageOrderValue = totalOrders > 0
                ? totalGMV.divide(new BigDecimal(totalOrders), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        data.put("arpu", averageOrderValue);

        BigDecimal totalDiscount = list.stream()
                .map(item -> item.getDiscountAmount() != null ? item.getDiscountAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal discountRatio = totalGMV.compareTo(BigDecimal.ZERO) > 0
                ? totalDiscount.divide(totalGMV, 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"))
                : BigDecimal.ZERO;
        data.put("discountRatio", discountRatio.setScale(2, RoundingMode.HALF_UP));

        Map<String, List<UserPurchaseBehavior>> categoryGroup = list.stream()
                .filter(item -> item.getCategoryLv1() != null && !item.getCategoryLv1().isEmpty())
                .collect(Collectors.groupingBy(UserPurchaseBehavior::getCategoryLv1));

        List<LinkedHashMap<String, Object>> topCategories = categoryGroup.entrySet().stream()
                .map(entry -> {
                    LinkedHashMap<String, Object> category = new LinkedHashMap<>();
                    category.put("categoryName", entry.getKey());
                    BigDecimal categorySales = entry.getValue().stream()
                            .map(item -> item.getTotalAmount() != null ? item.getTotalAmount() : BigDecimal.ZERO)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    category.put("totalSales", categorySales.setScale(2, RoundingMode.HALF_UP));
                    category.put("orderCount", entry.getValue().size());
                    return category;
                })
                .sorted((a, b) -> ((BigDecimal) b.get("totalSales")).compareTo((BigDecimal) a.get("totalSales")))
                .limit(5)
                .collect(Collectors.toList());
        data.put("topCategories", topCategories);

        return data;
    }

    private LinkedHashMap<String, Object> analyzeCustomerInsights(List<UserPurchaseBehavior> list) {
        LinkedHashMap<String, Object> data = new LinkedHashMap<>();

        Map<String, Long> genderDistribution = list.stream()
                .filter(item -> item.getGender() != null && !item.getGender().isEmpty())
                .collect(Collectors.groupingBy(UserPurchaseBehavior::getGender, Collectors.counting()));
        data.put("genderDistribution", genderDistribution);

        Map<String, Long> ageDistribution = list.stream()
                .filter(item -> item.getAgeRange() != null && !item.getAgeRange().isEmpty())
                .collect(Collectors.groupingBy(UserPurchaseBehavior::getAgeRange, Collectors.counting()));
        data.put("ageDistribution", ageDistribution);

        Map<String, Long> cityLevelDistribution = list.stream()
                .filter(item -> item.getCityLevel() != null && !item.getCityLevel().isEmpty())
                .collect(Collectors.groupingBy(UserPurchaseBehavior::getCityLevel, Collectors.counting()));
        data.put("cityLevelDistribution", cityLevelDistribution);

        Map<String, Long> cityDistribution = list.stream()
                .filter(item -> item.getResidenceCity() != null && !item.getResidenceCity().isEmpty())
                .collect(Collectors.groupingBy(UserPurchaseBehavior::getResidenceCity, Collectors.counting()));

        List<Map.Entry<String, Long>> topCities = cityDistribution.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(10)
                .collect(Collectors.toList());
        data.put("topCities", topCities);

        Map<Integer, Long> loyaltyDistribution = list.stream()
                .filter(item -> item.getCustomerLoyalty() != null)
                .collect(Collectors.groupingBy(UserPurchaseBehavior::getCustomerLoyalty, Collectors.counting()));
        data.put("loyaltyDistribution", loyaltyDistribution);

        return data;
    }

    private LinkedHashMap<String, Object> analyzeMarketingAndRetention(List<UserPurchaseBehavior> list) {
        LinkedHashMap<String, Object> data = new LinkedHashMap<>();

        int repurchaseWarningThreshold = 30;
        List<UserPurchaseBehavior> repurchaseWarnings = list.stream()
                .filter(item -> item.getRepurchaseCycle() != null && item.getRepurchaseCycle() <= repurchaseWarningThreshold)
                .collect(Collectors.toList());

        LinkedHashMap<String, Object> repurchaseData = new LinkedHashMap<>();
        repurchaseData.put("warningCount", repurchaseWarnings.size());
        repurchaseData.put("threshold", repurchaseWarningThreshold);

        Map<Integer, Long> cycleDistribution = list.stream()
                .filter(item -> item.getRepurchaseCycle() != null)
                .collect(Collectors.groupingBy(UserPurchaseBehavior::getRepurchaseCycle, Collectors.counting()));
        repurchaseData.put("cycleDistribution", cycleDistribution);
        data.put("repurchaseWarning", repurchaseData);

        Map<String, Long> channelDistribution = list.stream()
                .filter(item -> item.getPurchaseChannel() != null && !item.getPurchaseChannel().isEmpty())
                .collect(Collectors.groupingBy(UserPurchaseBehavior::getPurchaseChannel, Collectors.counting()));

        long totalOrders = list.size();
        List<LinkedHashMap<String, Object>> channelAnalysis = channelDistribution.entrySet().stream()
                .map(entry -> {
                    LinkedHashMap<String, Object> channel = new LinkedHashMap<>();
                    channel.put("channelName", entry.getKey());
                    channel.put("orderCount", entry.getValue());
                    BigDecimal percentage = totalOrders > 0
                            ? new BigDecimal(entry.getValue()).divide(new BigDecimal(totalOrders), 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"))
                            : BigDecimal.ZERO;
                    channel.put("percentage", percentage.setScale(2, RoundingMode.HALF_UP));
                    return channel;
                })
                .sorted((a, b) -> ((Long) b.get("orderCount")).compareTo((Long) a.get("orderCount")))
                .collect(Collectors.toList());
        data.put("channelAnalysis", channelAnalysis);

        return data;
    }

    private LinkedHashMap<String, Object> monitorOperationsAndQuality(List<UserPurchaseBehavior> list) {
        LinkedHashMap<String, Object> data = new LinkedHashMap<>();

        long totalOrders = list.size();
        long returnOrders = list.stream()
                .filter(item -> "是".equals(item.getIsReturn()))
                .count();

        LinkedHashMap<String, Object> returnFunnel = new LinkedHashMap<>();
        returnFunnel.put("totalOrders", totalOrders);
        returnFunnel.put("returnOrders", returnOrders);
        BigDecimal returnRate = totalOrders > 0
                ? new BigDecimal(returnOrders).divide(new BigDecimal(totalOrders), 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"))
                : BigDecimal.ZERO;
        returnFunnel.put("returnRate", returnRate.setScale(2, RoundingMode.HALF_UP));
        data.put("returnFunnel", returnFunnel);

        Map<String, Long> returnReasonStats = list.stream()
                .filter(item -> "是".equals(item.getIsReturn()) && item.getReturnReason() != null && !item.getReturnReason().isEmpty())
                .collect(Collectors.groupingBy(UserPurchaseBehavior::getReturnReason, Collectors.counting()));

        List<Map.Entry<String, Long>> topReturnReasons = returnReasonStats.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(10)
                .collect(Collectors.toList());
        data.put("topReturnReasons", topReturnReasons);

        Map<String, List<Integer>> logisticsDurationMap = list.stream()
                .filter(item -> item.getLogisticsMethod() != null
                        && !item.getLogisticsMethod().isEmpty()
                        && item.getLogisticsDuration() != null)
                .collect(Collectors.groupingBy(
                        UserPurchaseBehavior::getLogisticsMethod,
                        Collectors.mapping(UserPurchaseBehavior::getLogisticsDuration, Collectors.toList())
                ));

        List<LinkedHashMap<String, Object>> logisticsPerformance = logisticsDurationMap.entrySet().stream()
                .map(entry -> {
                    LinkedHashMap<String, Object> logistics = new LinkedHashMap<>();
                    logistics.put("method", entry.getKey());

                    List<Integer> durations = entry.getValue();
                    double avgDuration = durations.stream().mapToInt(Integer::intValue).average().orElse(0.0);
                    logistics.put("avgDuration", Math.round(avgDuration * 100.0) / 100.0);
                    logistics.put("totalOrders", durations.size());

                    int maxDuration = durations.stream().mapToInt(Integer::intValue).max().orElse(0);
                    int minDuration = durations.stream().mapToInt(Integer::intValue).min().orElse(0);
                    logistics.put("maxDuration", maxDuration);
                    logistics.put("minDuration", minDuration);

                    return logistics;
                })
                .sorted((a, b) -> Double.compare((double) b.get("avgDuration"), (double) a.get("avgDuration")))
                .collect(Collectors.toList());
        data.put("logisticsPerformance", logisticsPerformance);

        List<LinkedHashMap<String, Object>> highNegativeReviewProducts = list.stream()
                .filter(item -> item.getNegativeReviewRate() != null && item.getNegativeReviewRate().compareTo(new BigDecimal("0.1")) > 0)
                .sorted((a, b) -> b.getNegativeReviewRate().compareTo(a.getNegativeReviewRate()))
                .limit(10)
                .map(item -> {
                    LinkedHashMap<String, Object> product = new LinkedHashMap<>();
                    product.put("productId", item.getProductId());
                    product.put("productName", item.getProductName());
                    product.put("brand", item.getBrand());
                    product.put("negativeReviewRate", item.getNegativeReviewRate());
                    return product;
                })
                .collect(Collectors.toList());
        data.put("highNegativeReviewProducts", highNegativeReviewProducts);

        return data;
    }
}
