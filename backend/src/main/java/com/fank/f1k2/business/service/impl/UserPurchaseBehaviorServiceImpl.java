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




    /**
     * 查询人口统计学分布统计
     *
     * @return 结果
     */
    @Override
    public LinkedHashMap<String, Object> queryDemographicsStats() {
        List<UserPurchaseBehavior> list = this.list();

        if (list == null || list.isEmpty()) {
            return new LinkedHashMap<>();
        }

        LinkedHashMap<String, Object> result = new LinkedHashMap<>();

        result.put("ageGenderAnalysis", analyzeAgeGenderDistribution(list));
        result.put("occupationAnalysis", analyzeOccupationDistribution(list));
        result.put("ageOccupationGenderAnalysis", analyzeAgeOccupationGenderCross(list));
        result.put("categoryPreferenceByDemographics", analyzeCategoryPreferenceByDemographics(list));

        return result;
    }

    private LinkedHashMap<String, Object> analyzeAgeGenderDistribution(List<UserPurchaseBehavior> list) {
        LinkedHashMap<String, Object> data = new LinkedHashMap<>();

        Map<String, Map<String, List<UserPurchaseBehavior>>> ageGenderGroup = list.stream()
                .filter(item -> item.getAgeRange() != null && !item.getAgeRange().isEmpty()
                        && item.getGender() != null && !item.getGender().isEmpty())
                .collect(Collectors.groupingBy(
                        UserPurchaseBehavior::getAgeRange,
                        Collectors.groupingBy(UserPurchaseBehavior::getGender)
                ));

        List<LinkedHashMap<String, Object>> ageGenderStats = new java.util.ArrayList<>();

        for (Map.Entry<String, Map<String, List<UserPurchaseBehavior>>> ageEntry : ageGenderGroup.entrySet()) {
            String ageRange = ageEntry.getKey();
            Map<String, List<UserPurchaseBehavior>> genderMap = ageEntry.getValue();

            for (Map.Entry<String, List<UserPurchaseBehavior>> genderEntry : genderMap.entrySet()) {
                String gender = genderEntry.getKey();
                List<UserPurchaseBehavior> groupList = genderEntry.getValue();

                LinkedHashMap<String, Object> stats = new LinkedHashMap<>();
                stats.put("ageRange", ageRange);
                stats.put("gender", "F".equals(gender) ? "女" : "M".equals(gender) ? "男" : gender);

                long orderCount = groupList.size();
                stats.put("orderCount", orderCount);

                int totalQuantity = groupList.stream()
                        .mapToInt(item -> item.getPurchaseQuantity() != null ? item.getPurchaseQuantity() : 0)
                        .sum();
                stats.put("purchaseQuantity", totalQuantity);

                BigDecimal totalAmount = groupList.stream()
                        .map(item -> item.getTotalAmount() != null ? item.getTotalAmount() : BigDecimal.ZERO)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                stats.put("totalAmount", totalAmount.setScale(2, RoundingMode.HALF_UP));

                BigDecimal avgPrice = orderCount > 0
                        ? totalAmount.divide(new BigDecimal(orderCount), 2, RoundingMode.HALF_UP)
                        : BigDecimal.ZERO;
                stats.put("averagePrice", avgPrice);

                ageGenderStats.add(stats);
            }
        }

        ageGenderStats.sort((a, b) -> {
            int ageCompare = ((String) a.get("ageRange")).compareTo((String) b.get("ageRange"));
            if (ageCompare != 0) return ageCompare;
            return ((String) a.get("gender")).compareTo((String) b.get("gender"));
        });

        data.put("details", ageGenderStats);

        Map<String, Long> ageOrderCount = list.stream()
                .filter(item -> item.getAgeRange() != null && !item.getAgeRange().isEmpty())
                .collect(Collectors.groupingBy(UserPurchaseBehavior::getAgeRange, Collectors.counting()));

        data.put("ageOrderCount", ageOrderCount);

        Map<String, Long> genderOrderCount = list.stream()
                .filter(item -> item.getGender() != null && !item.getGender().isEmpty())
                .collect(Collectors.groupingBy(UserPurchaseBehavior::getGender, Collectors.counting()));
        data.put("genderOrderCount", genderOrderCount);

        return data;
    }

    private LinkedHashMap<String, Object> analyzeOccupationDistribution(List<UserPurchaseBehavior> list) {
        LinkedHashMap<String, Object> data = new LinkedHashMap<>();

        Map<String, List<UserPurchaseBehavior>> occupationGroup = list.stream()
                .filter(item -> item.getOccupation() != null && !item.getOccupation().isEmpty())
                .collect(Collectors.groupingBy(UserPurchaseBehavior::getOccupation));

        List<LinkedHashMap<String, Object>> occupationStats = occupationGroup.entrySet().stream()
                .map(entry -> {
                    String occupation = entry.getKey();
                    List<UserPurchaseBehavior> groupList = entry.getValue();

                    LinkedHashMap<String, Object> stats = new LinkedHashMap<>();
                    stats.put("occupation", occupation);

                    long orderCount = groupList.size();
                    stats.put("orderCount", orderCount);

                    int totalQuantity = groupList.stream()
                            .mapToInt(item -> item.getPurchaseQuantity() != null ? item.getPurchaseQuantity() : 0)
                            .sum();
                    stats.put("purchaseQuantity", totalQuantity);

                    BigDecimal totalAmount = groupList.stream()
                            .map(item -> item.getTotalAmount() != null ? item.getTotalAmount() : BigDecimal.ZERO)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    stats.put("totalAmount", totalAmount.setScale(2, RoundingMode.HALF_UP));

                    BigDecimal avgPrice = orderCount > 0
                            ? totalAmount.divide(new BigDecimal(orderCount), 2, RoundingMode.HALF_UP)
                            : BigDecimal.ZERO;
                    stats.put("averagePrice", avgPrice);

                    return stats;
                })
                .sorted((a, b) -> ((Long) b.get("orderCount")).compareTo((Long) a.get("orderCount")))
                .collect(Collectors.toList());

        data.put("occupationStats", occupationStats);

        return data;
    }

    private LinkedHashMap<String, Object> analyzeAgeOccupationGenderCross(List<UserPurchaseBehavior> list) {
        LinkedHashMap<String, Object> data = new LinkedHashMap<>();

        Map<String, Map<String, Map<String, List<UserPurchaseBehavior>>>> crossGroup = list.stream()
                .filter(item -> item.getAgeRange() != null && !item.getAgeRange().isEmpty()
                        && item.getOccupation() != null && !item.getOccupation().isEmpty()
                        && item.getGender() != null && !item.getGender().isEmpty())
                .collect(Collectors.groupingBy(
                        UserPurchaseBehavior::getAgeRange,
                        Collectors.groupingBy(
                                UserPurchaseBehavior::getOccupation,
                                Collectors.groupingBy(UserPurchaseBehavior::getGender)
                        )
                ));

        List<LinkedHashMap<String, Object>> crossStats = new java.util.ArrayList<>();

        for (Map.Entry<String, Map<String, Map<String, List<UserPurchaseBehavior>>>> ageEntry : crossGroup.entrySet()) {
            for (Map.Entry<String, Map<String, List<UserPurchaseBehavior>>> occEntry : ageEntry.getValue().entrySet()) {
                for (Map.Entry<String, List<UserPurchaseBehavior>> genderEntry : occEntry.getValue().entrySet()) {
                    List<UserPurchaseBehavior> groupList = genderEntry.getValue();

                    LinkedHashMap<String, Object> stats = new LinkedHashMap<>();
                    stats.put("ageRange", ageEntry.getKey());
                    stats.put("occupation", occEntry.getKey());
                    stats.put("gender", "F".equals(genderEntry.getKey()) ? "女" : "M".equals(genderEntry.getKey()) ? "男" : genderEntry.getKey());

                    long orderCount = groupList.size();
                    stats.put("orderCount", orderCount);

                    int totalQuantity = groupList.stream()
                            .mapToInt(item -> item.getPurchaseQuantity() != null ? item.getPurchaseQuantity() : 0)
                            .sum();
                    stats.put("purchaseQuantity", totalQuantity);

                    BigDecimal totalAmount = groupList.stream()
                            .map(item -> item.getTotalAmount() != null ? item.getTotalAmount() : BigDecimal.ZERO)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    stats.put("totalAmount", totalAmount.setScale(2, RoundingMode.HALF_UP));

                    BigDecimal avgPrice = orderCount > 0
                            ? totalAmount.divide(new BigDecimal(orderCount), 2, RoundingMode.HALF_UP)
                            : BigDecimal.ZERO;
                    stats.put("averagePrice", avgPrice);

                    crossStats.add(stats);
                }
            }
        }

        crossStats.sort((a, b) -> ((Long) b.get("orderCount")).compareTo((Long) a.get("orderCount")));

        List<LinkedHashMap<String, Object>> topGroups = crossStats.stream()
                .limit(20)
                .collect(Collectors.toList());

        data.put("topDemographicGroups", topGroups);

        return data;
    }

    private LinkedHashMap<String, Object> analyzeCategoryPreferenceByDemographics(List<UserPurchaseBehavior> list) {
        LinkedHashMap<String, Object> data = new LinkedHashMap<>();

        Map<String, Map<String, List<UserPurchaseBehavior>>> categoryGenderGroup = list.stream()
                .filter(item -> item.getCategoryLv1() != null && !item.getCategoryLv1().isEmpty()
                        && item.getGender() != null && !item.getGender().isEmpty())
                .collect(Collectors.groupingBy(
                        UserPurchaseBehavior::getCategoryLv1,
                        Collectors.groupingBy(UserPurchaseBehavior::getGender)
                ));

        List<LinkedHashMap<String, Object>> categoryGenderStats = new java.util.ArrayList<>();

        for (Map.Entry<String, Map<String, List<UserPurchaseBehavior>>> categoryEntry : categoryGenderGroup.entrySet()) {
            String category = categoryEntry.getKey();
            Map<String, List<UserPurchaseBehavior>> genderMap = categoryEntry.getValue();

            for (Map.Entry<String, List<UserPurchaseBehavior>> genderEntry : genderMap.entrySet()) {
                String gender = genderEntry.getKey();
                List<UserPurchaseBehavior> groupList = genderEntry.getValue();

                LinkedHashMap<String, Object> stats = new LinkedHashMap<>();
                stats.put("category", category);
                stats.put("gender", "F".equals(gender) ? "女" : "M".equals(gender) ? "男" : gender);

                long orderCount = groupList.size();
                stats.put("orderCount", orderCount);

                BigDecimal totalAmount = groupList.stream()
                        .map(item -> item.getTotalAmount() != null ? item.getTotalAmount() : BigDecimal.ZERO)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                stats.put("totalAmount", totalAmount.setScale(2, RoundingMode.HALF_UP));

                categoryGenderStats.add(stats);
            }
        }

        categoryGenderStats.sort((a, b) -> ((Long) b.get("orderCount")).compareTo((Long) a.get("orderCount")));

        data.put("categoryGenderPreference", categoryGenderStats);

        Map<String, Map<String, List<UserPurchaseBehavior>>> categoryAgeGroup = list.stream()
                .filter(item -> item.getCategoryLv1() != null && !item.getCategoryLv1().isEmpty()
                        && item.getAgeRange() != null && !item.getAgeRange().isEmpty())
                .collect(Collectors.groupingBy(
                        UserPurchaseBehavior::getCategoryLv1,
                        Collectors.groupingBy(UserPurchaseBehavior::getAgeRange)
                ));

        List<LinkedHashMap<String, Object>> categoryAgeStats = new java.util.ArrayList<>();

        for (Map.Entry<String, Map<String, List<UserPurchaseBehavior>>> categoryEntry : categoryAgeGroup.entrySet()) {
            String category = categoryEntry.getKey();
            Map<String, List<UserPurchaseBehavior>> ageMap = categoryEntry.getValue();

            for (Map.Entry<String, List<UserPurchaseBehavior>> ageEntry : ageMap.entrySet()) {
                String ageRange = ageEntry.getKey();
                List<UserPurchaseBehavior> groupList = ageEntry.getValue();

                LinkedHashMap<String, Object> stats = new LinkedHashMap<>();
                stats.put("category", category);
                stats.put("ageRange", ageRange);

                long orderCount = groupList.size();
                stats.put("orderCount", orderCount);

                BigDecimal totalAmount = groupList.stream()
                        .map(item -> item.getTotalAmount() != null ? item.getTotalAmount() : BigDecimal.ZERO)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                stats.put("totalAmount", totalAmount.setScale(2, RoundingMode.HALF_UP));

                categoryAgeStats.add(stats);
            }
        }

        categoryAgeStats.sort((a, b) -> ((Long) b.get("orderCount")).compareTo((Long) a.get("orderCount")));

        data.put("categoryAgePreference", categoryAgeStats);

        return data;
    }


    /**
     * 查询地域差异分析统计
     *
     * @return 结果
     */
    @Override
    public LinkedHashMap<String, Object> queryRegionalAnalysis() {
        List<UserPurchaseBehavior> list = this.list();

        if (list == null || list.isEmpty()) {
            return new LinkedHashMap<>();
        }

        LinkedHashMap<String, Object> result = new LinkedHashMap<>();

        result.put("cityLevelComparison", analyzeCityLevelComparison(list));
        result.put("cityCategoryComparison", analyzeCityCategoryComparison(list));
        result.put("topCitiesAnalysis", analyzeTopCities(list));
        result.put("regionalCategoryPreference", analyzeRegionalCategoryPreference(list));
        result.put("regionalConsumptionPatterns", analyzeRegionalConsumptionPatterns(list));

        return result;
    }

    private LinkedHashMap<String, Object> analyzeCityLevelComparison(List<UserPurchaseBehavior> list) {
        LinkedHashMap<String, Object> data = new LinkedHashMap<>();

        Map<String, List<UserPurchaseBehavior>> cityLevelGroup = list.stream()
                .filter(item -> item.getCityLevel() != null && !item.getCityLevel().isEmpty())
                .collect(Collectors.groupingBy(UserPurchaseBehavior::getCityLevel));

        List<LinkedHashMap<String, Object>> cityLevelStats = cityLevelGroup.entrySet().stream()
                .map(entry -> {
                    String cityLevel = entry.getKey();
                    List<UserPurchaseBehavior> groupList = entry.getValue();

                    LinkedHashMap<String, Object> stats = new LinkedHashMap<>();
                    stats.put("cityLevel", cityLevel);

                    long orderCount = groupList.size();
                    stats.put("orderCount", orderCount);

                    int totalQuantity = groupList.stream()
                            .mapToInt(item -> item.getPurchaseQuantity() != null ? item.getPurchaseQuantity() : 0)
                            .sum();
                    stats.put("purchaseQuantity", totalQuantity);

                    BigDecimal totalAmount = groupList.stream()
                            .map(item -> item.getTotalAmount() != null ? item.getTotalAmount() : BigDecimal.ZERO)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    stats.put("totalAmount", totalAmount.setScale(2, RoundingMode.HALF_UP));

                    BigDecimal avgPrice = orderCount > 0
                            ? totalAmount.divide(new BigDecimal(orderCount), 2, RoundingMode.HALF_UP)
                            : BigDecimal.ZERO;
                    stats.put("averagePrice", avgPrice);

                    BigDecimal avgQuantity = orderCount > 0
                            ? new BigDecimal(totalQuantity).divide(new BigDecimal(orderCount), 2, RoundingMode.HALF_UP)
                            : BigDecimal.ZERO;
                    stats.put("averageQuantity", avgQuantity);

                    BigDecimal totalDiscount = groupList.stream()
                            .map(item -> item.getDiscountAmount() != null ? item.getDiscountAmount() : BigDecimal.ZERO)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    stats.put("totalDiscount", totalDiscount.setScale(2, RoundingMode.HALF_UP));

                    BigDecimal discountRatio = totalAmount.compareTo(BigDecimal.ZERO) > 0
                            ? totalDiscount.divide(totalAmount, 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"))
                            : BigDecimal.ZERO;
                    stats.put("discountRatio", discountRatio.setScale(2, RoundingMode.HALF_UP));

                    double avgRepurchaseCycle = groupList.stream()
                            .filter(item -> item.getRepurchaseCycle() != null)
                            .mapToInt(UserPurchaseBehavior::getRepurchaseCycle)
                            .average()
                            .orElse(0.0);
                    stats.put("avgRepurchaseCycle", Math.round(avgRepurchaseCycle * 100.0) / 100.0);

                    int returnOrders = (int) groupList.stream()
                            .filter(item -> "是".equals(item.getIsReturn()))
                            .count();
                    BigDecimal returnRate = orderCount > 0
                            ? new BigDecimal(returnOrders).divide(new BigDecimal(orderCount), 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"))
                            : BigDecimal.ZERO;
                    stats.put("returnRate", returnRate.setScale(2, RoundingMode.HALF_UP));

                    return stats;
                })
                .sorted((a, b) -> ((Long) b.get("orderCount")).compareTo((Long) a.get("orderCount")))
                .collect(Collectors.toList());

        data.put("cityLevelStats", cityLevelStats);

        Map<String, Long> cityLevelOrderCount = cityLevelGroup.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> (long) entry.getValue().size()
                ));
        data.put("cityLevelOrderCount", cityLevelOrderCount);

        return data;
    }

    private LinkedHashMap<String, Object> analyzeCityCategoryComparison(List<UserPurchaseBehavior> list) {
        LinkedHashMap<String, Object> data = new LinkedHashMap<>();

        Map<String, List<UserPurchaseBehavior>> cityCategoryGroup = list.stream()
                .filter(item -> item.getCityCategory() != null && !item.getCityCategory().isEmpty())
                .collect(Collectors.groupingBy(UserPurchaseBehavior::getCityCategory));

        List<LinkedHashMap<String, Object>> cityCategoryStats = cityCategoryGroup.entrySet().stream()
                .map(entry -> {
                    String cityCategory = entry.getKey();
                    List<UserPurchaseBehavior> groupList = entry.getValue();

                    LinkedHashMap<String, Object> stats = new LinkedHashMap<>();
                    stats.put("cityCategory", cityCategory);

                    long orderCount = groupList.size();
                    stats.put("orderCount", orderCount);

                    int totalQuantity = groupList.stream()
                            .mapToInt(item -> item.getPurchaseQuantity() != null ? item.getPurchaseQuantity() : 0)
                            .sum();
                    stats.put("purchaseQuantity", totalQuantity);

                    BigDecimal totalAmount = groupList.stream()
                            .map(item -> item.getTotalAmount() != null ? item.getTotalAmount() : BigDecimal.ZERO)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    stats.put("totalAmount", totalAmount.setScale(2, RoundingMode.HALF_UP));

                    BigDecimal avgPrice = orderCount > 0
                            ? totalAmount.divide(new BigDecimal(orderCount), 2, RoundingMode.HALF_UP)
                            : BigDecimal.ZERO;
                    stats.put("averagePrice", avgPrice);

                    BigDecimal avgQuantity = orderCount > 0
                            ? new BigDecimal(totalQuantity).divide(new BigDecimal(orderCount), 2, RoundingMode.HALF_UP)
                            : BigDecimal.ZERO;
                    stats.put("averageQuantity", avgQuantity);

                    BigDecimal totalDiscount = groupList.stream()
                            .map(item -> item.getDiscountAmount() != null ? item.getDiscountAmount() : BigDecimal.ZERO)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    stats.put("totalDiscount", totalDiscount.setScale(2, RoundingMode.HALF_UP));

                    BigDecimal discountRatio = totalAmount.compareTo(BigDecimal.ZERO) > 0
                            ? totalDiscount.divide(totalAmount, 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"))
                            : BigDecimal.ZERO;
                    stats.put("discountRatio", discountRatio.setScale(2, RoundingMode.HALF_UP));

                    double avgRepurchaseCycle = groupList.stream()
                            .filter(item -> item.getRepurchaseCycle() != null)
                            .mapToInt(UserPurchaseBehavior::getRepurchaseCycle)
                            .average()
                            .orElse(0.0);
                    stats.put("avgRepurchaseCycle", Math.round(avgRepurchaseCycle * 100.0) / 100.0);

                    int returnOrders = (int) groupList.stream()
                            .filter(item -> "是".equals(item.getIsReturn()))
                            .count();
                    BigDecimal returnRate = orderCount > 0
                            ? new BigDecimal(returnOrders).divide(new BigDecimal(orderCount), 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"))
                            : BigDecimal.ZERO;
                    stats.put("returnRate", returnRate.setScale(2, RoundingMode.HALF_UP));

                    return stats;
                })
                .sorted((a, b) -> ((Long) b.get("orderCount")).compareTo((Long) a.get("orderCount")))
                .collect(Collectors.toList());

        data.put("cityCategoryStats", cityCategoryStats);

        return data;
    }

    private LinkedHashMap<String, Object> analyzeTopCities(List<UserPurchaseBehavior> list) {
        LinkedHashMap<String, Object> data = new LinkedHashMap<>();

        Map<String, List<UserPurchaseBehavior>> cityGroup = list.stream()
                .filter(item -> item.getResidenceCity() != null && !item.getResidenceCity().isEmpty())
                .collect(Collectors.groupingBy(UserPurchaseBehavior::getResidenceCity));

        List<LinkedHashMap<String, Object>> topCities = cityGroup.entrySet().stream()
                .map(entry -> {
                    String city = entry.getKey();
                    List<UserPurchaseBehavior> groupList = entry.getValue();

                    LinkedHashMap<String, Object> stats = new LinkedHashMap<>();
                    stats.put("city", city);

                    long orderCount = groupList.size();
                    stats.put("orderCount", orderCount);

                    int totalQuantity = groupList.stream()
                            .mapToInt(item -> item.getPurchaseQuantity() != null ? item.getPurchaseQuantity() : 0)
                            .sum();
                    stats.put("purchaseQuantity", totalQuantity);

                    BigDecimal totalAmount = groupList.stream()
                            .map(item -> item.getTotalAmount() != null ? item.getTotalAmount() : BigDecimal.ZERO)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    stats.put("totalAmount", totalAmount.setScale(2, RoundingMode.HALF_UP));

                    BigDecimal avgPrice = orderCount > 0
                            ? totalAmount.divide(new BigDecimal(orderCount), 2, RoundingMode.HALF_UP)
                            : BigDecimal.ZERO;
                    stats.put("averagePrice", avgPrice);

                    BigDecimal avgQuantity = orderCount > 0
                            ? new BigDecimal(totalQuantity).divide(new BigDecimal(orderCount), 2, RoundingMode.HALF_UP)
                            : BigDecimal.ZERO;
                    stats.put("averageQuantity", avgQuantity);

                    return stats;
                })
                .sorted((a, b) -> ((Long) b.get("orderCount")).compareTo((Long) a.get("orderCount")))
                .limit(15)
                .collect(Collectors.toList());

        data.put("topCities", topCities);

        return data;
    }

    private LinkedHashMap<String, Object> analyzeRegionalCategoryPreference(List<UserPurchaseBehavior> list) {
        LinkedHashMap<String, Object> data = new LinkedHashMap<>();

        Map<String, Map<String, List<UserPurchaseBehavior>>> cityLevelCategoryGroup = list.stream()
                .filter(item -> item.getCityLevel() != null && !item.getCityLevel().isEmpty()
                        && item.getCategoryLv1() != null && !item.getCategoryLv1().isEmpty())
                .collect(Collectors.groupingBy(
                        UserPurchaseBehavior::getCityLevel,
                        Collectors.groupingBy(UserPurchaseBehavior::getCategoryLv1)
                ));

        List<LinkedHashMap<String, Object>> cityLevelCategoryStats = new java.util.ArrayList<>();

        for (Map.Entry<String, Map<String, List<UserPurchaseBehavior>>> levelEntry : cityLevelCategoryGroup.entrySet()) {
            String cityLevel = levelEntry.getKey();
            Map<String, List<UserPurchaseBehavior>> categoryMap = levelEntry.getValue();

            for (Map.Entry<String, List<UserPurchaseBehavior>> categoryEntry : categoryMap.entrySet()) {
                String category = categoryEntry.getKey();
                List<UserPurchaseBehavior> groupList = categoryEntry.getValue();

                LinkedHashMap<String, Object> stats = new LinkedHashMap<>();
                stats.put("cityLevel", cityLevel);
                stats.put("category", category);

                long orderCount = groupList.size();
                stats.put("orderCount", orderCount);

                BigDecimal totalAmount = groupList.stream()
                        .map(item -> item.getTotalAmount() != null ? item.getTotalAmount() : BigDecimal.ZERO)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                stats.put("totalAmount", totalAmount.setScale(2, RoundingMode.HALF_UP));

                int totalQuantity = groupList.stream()
                        .mapToInt(item -> item.getPurchaseQuantity() != null ? item.getPurchaseQuantity() : 0)
                        .sum();
                stats.put("purchaseQuantity", totalQuantity);

                BigDecimal avgPrice = orderCount > 0
                        ? totalAmount.divide(new BigDecimal(orderCount), 2, RoundingMode.HALF_UP)
                        : BigDecimal.ZERO;
                stats.put("averagePrice", avgPrice);

                cityLevelCategoryStats.add(stats);
            }
        }

        cityLevelCategoryStats.sort((a, b) -> {
            int levelCompare = ((String) a.get("cityLevel")).compareTo((String) b.get("cityLevel"));
            if (levelCompare != 0) return levelCompare;
            return ((Long) b.get("orderCount")).compareTo((Long) a.get("orderCount"));
        });

        data.put("cityLevelCategoryPreference", cityLevelCategoryStats);

        Map<String, Map<String, List<UserPurchaseBehavior>>> cityCategoryGroup = list.stream()
                .filter(item -> item.getCityCategory() != null && !item.getCityCategory().isEmpty()
                        && item.getCategoryLv1() != null && !item.getCategoryLv1().isEmpty())
                .collect(Collectors.groupingBy(
                        UserPurchaseBehavior::getCityCategory,
                        Collectors.groupingBy(UserPurchaseBehavior::getCategoryLv1)
                ));

        List<LinkedHashMap<String, Object>> cityCategoryStats = new java.util.ArrayList<>();

        for (Map.Entry<String, Map<String, List<UserPurchaseBehavior>>> categoryEntry : cityCategoryGroup.entrySet()) {
            String cityCategory = categoryEntry.getKey();
            Map<String, List<UserPurchaseBehavior>> categoryMap = categoryEntry.getValue();

            for (Map.Entry<String, List<UserPurchaseBehavior>> productCategoryEntry : categoryMap.entrySet()) {
                String category = productCategoryEntry.getKey();
                List<UserPurchaseBehavior> groupList = productCategoryEntry.getValue();

                LinkedHashMap<String, Object> stats = new LinkedHashMap<>();
                stats.put("cityCategory", cityCategory);
                stats.put("category", category);

                long orderCount = groupList.size();
                stats.put("orderCount", orderCount);

                BigDecimal totalAmount = groupList.stream()
                        .map(item -> item.getTotalAmount() != null ? item.getTotalAmount() : BigDecimal.ZERO)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                stats.put("totalAmount", totalAmount.setScale(2, RoundingMode.HALF_UP));

                int totalQuantity = groupList.stream()
                        .mapToInt(item -> item.getPurchaseQuantity() != null ? item.getPurchaseQuantity() : 0)
                        .sum();
                stats.put("purchaseQuantity", totalQuantity);

                BigDecimal avgPrice = orderCount > 0
                        ? totalAmount.divide(new BigDecimal(orderCount), 2, RoundingMode.HALF_UP)
                        : BigDecimal.ZERO;
                stats.put("averagePrice", avgPrice);

                cityCategoryStats.add(stats);
            }
        }

        cityCategoryStats.sort((a, b) -> {
            int categoryCompare = ((String) a.get("cityCategory")).compareTo((String) b.get("cityCategory"));
            if (categoryCompare != 0) return categoryCompare;
            return ((Long) b.get("orderCount")).compareTo((Long) a.get("orderCount"));
        });

        data.put("cityCategoryPreference", cityCategoryStats);

        return data;
    }

    private LinkedHashMap<String, Object> analyzeRegionalConsumptionPatterns(List<UserPurchaseBehavior> list) {
        LinkedHashMap<String, Object> data = new LinkedHashMap<>();

        Map<String, List<UserPurchaseBehavior>> cityLevelGroup = list.stream()
                .filter(item -> item.getCityLevel() != null && !item.getCityLevel().isEmpty())
                .collect(Collectors.groupingBy(UserPurchaseBehavior::getCityLevel));

        List<LinkedHashMap<String, Object>> consumptionPatterns = cityLevelGroup.entrySet().stream()
                .map(entry -> {
                    String cityLevel = entry.getKey();
                    List<UserPurchaseBehavior> groupList = entry.getValue();

                    LinkedHashMap<String, Object> pattern = new LinkedHashMap<>();
                    pattern.put("cityLevel", cityLevel);

                    Map<String, Long> channelDistribution = groupList.stream()
                            .filter(item -> item.getPurchaseChannel() != null && !item.getPurchaseChannel().isEmpty())
                            .collect(Collectors.groupingBy(UserPurchaseBehavior::getPurchaseChannel, Collectors.counting()));

                    long totalOrders = groupList.size();
                    List<LinkedHashMap<String, Object>> channelStats = channelDistribution.entrySet().stream()
                            .map(channelEntry -> {
                                LinkedHashMap<String, Object> channel = new LinkedHashMap<>();
                                channel.put("channel", channelEntry.getKey());
                                channel.put("orderCount", channelEntry.getValue());
                                BigDecimal percentage = totalOrders > 0
                                        ? new BigDecimal(channelEntry.getValue()).divide(new BigDecimal(totalOrders), 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"))
                                        : BigDecimal.ZERO;
                                channel.put("percentage", percentage.setScale(2, RoundingMode.HALF_UP));
                                return channel;
                            })
                            .sorted((a, b) -> ((Long) b.get("orderCount")).compareTo((Long) a.get("orderCount")))
                            .collect(Collectors.toList());
                    pattern.put("channelDistribution", channelStats);

                    Map<String, Long> paymentDistribution = groupList.stream()
                            .filter(item -> item.getPaymentMethod() != null && !item.getPaymentMethod().isEmpty())
                            .collect(Collectors.groupingBy(UserPurchaseBehavior::getPaymentMethod, Collectors.counting()));

                    List<LinkedHashMap<String, Object>> paymentStats = paymentDistribution.entrySet().stream()
                            .map(paymentEntry -> {
                                LinkedHashMap<String, Object> payment = new LinkedHashMap<>();
                                payment.put("paymentMethod", paymentEntry.getKey());
                                payment.put("orderCount", paymentEntry.getValue());
                                BigDecimal percentage = totalOrders > 0
                                        ? new BigDecimal(paymentEntry.getValue()).divide(new BigDecimal(totalOrders), 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"))
                                        : BigDecimal.ZERO;
                                payment.put("percentage", percentage.setScale(2, RoundingMode.HALF_UP));
                                return payment;
                            })
                            .sorted((a, b) -> ((Long) b.get("orderCount")).compareTo((Long) a.get("orderCount")))
                            .collect(Collectors.toList());
                    pattern.put("paymentDistribution", paymentStats);

                    Map<String, Long> promotionDistribution = groupList.stream()
                            .filter(item -> item.getIsPromotion() != null && !item.getIsPromotion().isEmpty())
                            .collect(Collectors.groupingBy(UserPurchaseBehavior::getIsPromotion, Collectors.counting()));

                    List<LinkedHashMap<String, Object>> promotionStats = promotionDistribution.entrySet().stream()
                            .map(promoEntry -> {
                                LinkedHashMap<String, Object> promo = new LinkedHashMap<>();
                                promo.put("isPromotion", promoEntry.getKey());
                                promo.put("orderCount", promoEntry.getValue());
                                BigDecimal percentage = totalOrders > 0
                                        ? new BigDecimal(promoEntry.getValue()).divide(new BigDecimal(totalOrders), 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"))
                                        : BigDecimal.ZERO;
                                promo.put("percentage", percentage.setScale(2, RoundingMode.HALF_UP));
                                return promo;
                            })
                            .collect(Collectors.toList());
                    pattern.put("promotionDistribution", promotionStats);

                    Map<String, Long> timeSlotDistribution = groupList.stream()
                            .filter(item -> item.getPurchaseTimeSlot() != null && !item.getPurchaseTimeSlot().isEmpty())
                            .collect(Collectors.groupingBy(UserPurchaseBehavior::getPurchaseTimeSlot, Collectors.counting()));

                    List<LinkedHashMap<String, Object>> timeSlotStats = timeSlotDistribution.entrySet().stream()
                            .map(timeEntry -> {
                                LinkedHashMap<String, Object> timeSlot = new LinkedHashMap<>();
                                timeSlot.put("timeSlot", timeEntry.getKey());
                                timeSlot.put("orderCount", timeEntry.getValue());
                                BigDecimal percentage = totalOrders > 0
                                        ? new BigDecimal(timeEntry.getValue()).divide(new BigDecimal(totalOrders), 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"))
                                        : BigDecimal.ZERO;
                                timeSlot.put("percentage", percentage.setScale(2, RoundingMode.HALF_UP));
                                return timeSlot;
                            })
                            .sorted((a, b) -> ((Long) b.get("orderCount")).compareTo((Long) a.get("orderCount")))
                            .collect(Collectors.toList());
                    pattern.put("timeSlotDistribution", timeSlotStats);

                    Map<String, Long> seasonDistribution = groupList.stream()
                            .filter(item -> item.getConsumptionSeason() != null && !item.getConsumptionSeason().isEmpty())
                            .collect(Collectors.groupingBy(UserPurchaseBehavior::getConsumptionSeason, Collectors.counting()));

                    List<LinkedHashMap<String, Object>> seasonStats = seasonDistribution.entrySet().stream()
                            .map(seasonEntry -> {
                                LinkedHashMap<String, Object> season = new LinkedHashMap<>();
                                season.put("season", seasonEntry.getKey());
                                season.put("orderCount", seasonEntry.getValue());
                                BigDecimal percentage = totalOrders > 0
                                        ? new BigDecimal(seasonEntry.getValue()).divide(new BigDecimal(totalOrders), 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"))
                                        : BigDecimal.ZERO;
                                season.put("percentage", percentage.setScale(2, RoundingMode.HALF_UP));
                                return season;
                            })
                            .collect(Collectors.toList());
                    pattern.put("seasonDistribution", seasonStats);

                    return pattern;
                })
                .sorted((a, b) -> ((String) a.get("cityLevel")).compareTo((String) b.get("cityLevel")))
                .collect(Collectors.toList());

        data.put("consumptionPatterns", consumptionPatterns);

        return data;
    }




    /**
     * 查询品类偏好与品牌贡献度分析
     *
     * @return 结果
     */
    @Override
    public LinkedHashMap<String, Object> queryCategoryAndBrandAnalysis() {
        List<UserPurchaseBehavior> list = this.list();

        if (list == null || list.isEmpty()) {
            return new LinkedHashMap<>();
        }

        LinkedHashMap<String, Object> result = new LinkedHashMap<>();

        result.put("categorySalesAnalysis", analyzeCategorySales(list));
        result.put("categoryLevel2Analysis", analyzeCategoryLevel2Sales(list));
        result.put("brandContributionAnalysis", analyzeBrandContribution(list));
        result.put("categoryInsights", generateCategoryInsights(list));

        return result;
    }

    private LinkedHashMap<String, Object> analyzeCategorySales(List<UserPurchaseBehavior> list) {
        LinkedHashMap<String, Object> data = new LinkedHashMap<>();

        Map<String, List<UserPurchaseBehavior>> categoryGroup = list.stream()
                .filter(item -> item.getCategoryLv1() != null && !item.getCategoryLv1().isEmpty())
                .collect(Collectors.groupingBy(UserPurchaseBehavior::getCategoryLv1));

        long totalOrders = list.size();
        BigDecimal totalGMV = list.stream()
                .map(item -> item.getTotalAmount() != null ? item.getTotalAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<LinkedHashMap<String, Object>> categoryStats = categoryGroup.entrySet().stream()
                .map(entry -> {
                    String category = entry.getKey();
                    List<UserPurchaseBehavior> groupList = entry.getValue();

                    LinkedHashMap<String, Object> stats = new LinkedHashMap<>();
                    stats.put("categoryName", category);

                    long orderCount = groupList.size();
                    stats.put("orderCount", orderCount);

                    BigDecimal salesRatio = totalOrders > 0
                            ? new BigDecimal(orderCount).divide(new BigDecimal(totalOrders), 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"))
                            : BigDecimal.ZERO;
                    stats.put("salesRatio", salesRatio.setScale(2, RoundingMode.HALF_UP));

                    int totalQuantity = groupList.stream()
                            .mapToInt(item -> item.getPurchaseQuantity() != null ? item.getPurchaseQuantity() : 0)
                            .sum();
                    stats.put("purchaseQuantity", totalQuantity);

                    BigDecimal totalAmount = groupList.stream()
                            .map(item -> item.getTotalAmount() != null ? item.getTotalAmount() : BigDecimal.ZERO)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    stats.put("totalAmount", totalAmount.setScale(2, RoundingMode.HALF_UP));

                    BigDecimal gmvRatio = totalGMV.compareTo(BigDecimal.ZERO) > 0
                            ? totalAmount.divide(totalGMV, 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"))
                            : BigDecimal.ZERO;
                    stats.put("gmvRatio", gmvRatio.setScale(2, RoundingMode.HALF_UP));

                    BigDecimal avgPrice = orderCount > 0
                            ? totalAmount.divide(new BigDecimal(orderCount), 2, RoundingMode.HALF_UP)
                            : BigDecimal.ZERO;
                    stats.put("averagePrice", avgPrice);

                    BigDecimal avgQuantity = orderCount > 0
                            ? new BigDecimal(totalQuantity).divide(new BigDecimal(orderCount), 2, RoundingMode.HALF_UP)
                            : BigDecimal.ZERO;
                    stats.put("averageQuantity", avgQuantity);

                    BigDecimal totalDiscount = groupList.stream()
                            .map(item -> item.getDiscountAmount() != null ? item.getDiscountAmount() : BigDecimal.ZERO)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    stats.put("totalDiscount", totalDiscount.setScale(2, RoundingMode.HALF_UP));

                    BigDecimal discountRatio = totalAmount.compareTo(BigDecimal.ZERO) > 0
                            ? totalDiscount.divide(totalAmount, 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"))
                            : BigDecimal.ZERO;
                    stats.put("discountRatio", discountRatio.setScale(2, RoundingMode.HALF_UP));

                    double avgNegativeReviewRate = groupList.stream()
                            .filter(item -> item.getNegativeReviewRate() != null)
                            .mapToDouble(item -> item.getNegativeReviewRate().doubleValue())
                            .average()
                            .orElse(0.0);
                    stats.put("avgNegativeReviewRate", Math.round(avgNegativeReviewRate * 10000.0) / 10000.0);

                    int returnOrders = (int) groupList.stream()
                            .filter(item -> "是".equals(item.getIsReturn()))
                            .count();
                    BigDecimal returnRate = orderCount > 0
                            ? new BigDecimal(returnOrders).divide(new BigDecimal(orderCount), 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"))
                            : BigDecimal.ZERO;
                    stats.put("returnRate", returnRate.setScale(2, RoundingMode.HALF_UP));

                    return stats;
                })
                .sorted((a, b) -> ((BigDecimal) b.get("totalAmount")).compareTo((BigDecimal) a.get("totalAmount")))
                .collect(Collectors.toList());

        data.put("categoryStats", categoryStats);
        data.put("totalOrders", totalOrders);
        data.put("totalGMV", totalGMV.setScale(2, RoundingMode.HALF_UP));

        return data;
    }

    private LinkedHashMap<String, Object> analyzeCategoryLevel2Sales(List<UserPurchaseBehavior> list) {
        LinkedHashMap<String, Object> data = new LinkedHashMap<>();

        Map<String, Map<String, List<UserPurchaseBehavior>>> categoryLevel2Group = list.stream()
                .filter(item -> item.getCategoryLv1() != null && !item.getCategoryLv1().isEmpty()
                        && item.getCategoryLv2() != null && !item.getCategoryLv2().isEmpty())
                .collect(Collectors.groupingBy(
                        UserPurchaseBehavior::getCategoryLv1,
                        Collectors.groupingBy(UserPurchaseBehavior::getCategoryLv2)
                ));

        List<LinkedHashMap<String, Object>> level2Stats = new java.util.ArrayList<>();

        for (Map.Entry<String, Map<String, List<UserPurchaseBehavior>>> level1Entry : categoryLevel2Group.entrySet()) {
            String categoryLv1 = level1Entry.getKey();
            Map<String, List<UserPurchaseBehavior>> level2Map = level1Entry.getValue();

            for (Map.Entry<String, List<UserPurchaseBehavior>> level2Entry : level2Map.entrySet()) {
                String categoryLv2 = level2Entry.getKey();
                List<UserPurchaseBehavior> groupList = level2Entry.getValue();

                LinkedHashMap<String, Object> stats = new LinkedHashMap<>();
                stats.put("categoryLv1", categoryLv1);
                stats.put("categoryLv2", categoryLv2);

                long orderCount = groupList.size();
                stats.put("orderCount", orderCount);

                int totalQuantity = groupList.stream()
                        .mapToInt(item -> item.getPurchaseQuantity() != null ? item.getPurchaseQuantity() : 0)
                        .sum();
                stats.put("purchaseQuantity", totalQuantity);

                BigDecimal totalAmount = groupList.stream()
                        .map(item -> item.getTotalAmount() != null ? item.getTotalAmount() : BigDecimal.ZERO)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                stats.put("totalAmount", totalAmount.setScale(2, RoundingMode.HALF_UP));

                BigDecimal avgPrice = orderCount > 0
                        ? totalAmount.divide(new BigDecimal(orderCount), 2, RoundingMode.HALF_UP)
                        : BigDecimal.ZERO;
                stats.put("averagePrice", avgPrice);

                BigDecimal avgQuantity = orderCount > 0
                        ? new BigDecimal(totalQuantity).divide(new BigDecimal(orderCount), 2, RoundingMode.HALF_UP)
                        : BigDecimal.ZERO;
                stats.put("averageQuantity", avgQuantity);

                double avgNegativeReviewRate = groupList.stream()
                        .filter(item -> item.getNegativeReviewRate() != null)
                        .mapToDouble(item -> item.getNegativeReviewRate().doubleValue())
                        .average()
                        .orElse(0.0);
                stats.put("avgNegativeReviewRate", Math.round(avgNegativeReviewRate * 10000.0) / 10000.0);

                level2Stats.add(stats);
            }
        }

        level2Stats.sort((a, b) -> ((BigDecimal) b.get("totalAmount")).compareTo((BigDecimal) a.get("totalAmount")));

        data.put("level2CategoryStats", level2Stats);

        return data;
    }

    private LinkedHashMap<String, Object> analyzeBrandContribution(List<UserPurchaseBehavior> list) {
        LinkedHashMap<String, Object> data = new LinkedHashMap<>();

        Map<String, List<UserPurchaseBehavior>> brandGroup = list.stream()
                .filter(item -> item.getBrand() != null && !item.getBrand().isEmpty())
                .collect(Collectors.groupingBy(UserPurchaseBehavior::getBrand));

        long totalOrders = list.size();
        BigDecimal totalGMV = list.stream()
                .map(item -> item.getTotalAmount() != null ? item.getTotalAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<LinkedHashMap<String, Object>> brandStats = brandGroup.entrySet().stream()
                .map(entry -> {
                    String brand = entry.getKey();
                    List<UserPurchaseBehavior> groupList = entry.getValue();

                    LinkedHashMap<String, Object> stats = new LinkedHashMap<>();
                    stats.put("brandName", brand);

                    long orderCount = groupList.size();
                    stats.put("orderCount", orderCount);

                    BigDecimal gmvContribution = totalGMV.compareTo(BigDecimal.ZERO) > 0
                            ? groupList.stream()
                            .map(item -> item.getTotalAmount() != null ? item.getTotalAmount() : BigDecimal.ZERO)
                            .reduce(BigDecimal.ZERO, BigDecimal::add)
                            .divide(totalGMV, 4, RoundingMode.HALF_UP)
                            .multiply(new BigDecimal("100"))
                            : BigDecimal.ZERO;
                    stats.put("gmvContribution", gmvContribution.setScale(2, RoundingMode.HALF_UP));

                    BigDecimal totalAmount = groupList.stream()
                            .map(item -> item.getTotalAmount() != null ? item.getTotalAmount() : BigDecimal.ZERO)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    stats.put("totalAmount", totalAmount.setScale(2, RoundingMode.HALF_UP));

                    int totalQuantity = groupList.stream()
                            .mapToInt(item -> item.getPurchaseQuantity() != null ? item.getPurchaseQuantity() : 0)
                            .sum();
                    stats.put("purchaseQuantity", totalQuantity);

                    BigDecimal avgPrice = orderCount > 0
                            ? totalAmount.divide(new BigDecimal(orderCount), 2, RoundingMode.HALF_UP)
                            : BigDecimal.ZERO;
                    stats.put("averagePrice", avgPrice);

                    BigDecimal avgQuantity = orderCount > 0
                            ? new BigDecimal(totalQuantity).divide(new BigDecimal(orderCount), 2, RoundingMode.HALF_UP)
                            : BigDecimal.ZERO;
                    stats.put("averageQuantity", avgQuantity);

                    double avgNegativeReviewRate = groupList.stream()
                            .filter(item -> item.getNegativeReviewRate() != null)
                            .mapToDouble(item -> item.getNegativeReviewRate().doubleValue())
                            .average()
                            .orElse(0.0);
                    stats.put("avgNegativeReviewRate", Math.round(avgNegativeReviewRate * 10000.0) / 10000.0);

                    int returnOrders = (int) groupList.stream()
                            .filter(item -> "是".equals(item.getIsReturn()))
                            .count();
                    BigDecimal returnRate = orderCount > 0
                            ? new BigDecimal(returnOrders).divide(new BigDecimal(orderCount), 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"))
                            : BigDecimal.ZERO;
                    stats.put("returnRate", returnRate.setScale(2, RoundingMode.HALF_UP));

                    BigDecimal totalDiscount = groupList.stream()
                            .map(item -> item.getDiscountAmount() != null ? item.getDiscountAmount() : BigDecimal.ZERO)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    stats.put("totalDiscount", totalDiscount.setScale(2, RoundingMode.HALF_UP));

                    return stats;
                })
                .sorted((a, b) -> ((BigDecimal) b.get("totalAmount")).compareTo((BigDecimal) a.get("totalAmount")))
                .collect(Collectors.toList());

        data.put("brandStats", brandStats);

        List<LinkedHashMap<String, Object>> topBrands = brandStats.stream()
                .limit(10)
                .collect(Collectors.toList());
        data.put("topBrands", topBrands);

        List<LinkedHashMap<String, Object>> highNegativeReviewBrands = brandStats.stream()
                .filter(item -> ((Double) item.get("avgNegativeReviewRate")) > 0.1)
                .sorted((a, b) -> Double.compare((double) b.get("avgNegativeReviewRate"), (double) a.get("avgNegativeReviewRate")))
                .limit(10)
                .collect(Collectors.toList());
        data.put("highNegativeReviewBrands", highNegativeReviewBrands);

        data.put("totalOrders", totalOrders);
        data.put("totalGMV", totalGMV.setScale(2, RoundingMode.HALF_UP));

        return data;
    }

    private LinkedHashMap<String, Object> generateCategoryInsights(List<UserPurchaseBehavior> list) {
        LinkedHashMap<String, Object> data = new LinkedHashMap<>();

        Map<String, List<UserPurchaseBehavior>> categoryGroup = list.stream()
                .filter(item -> item.getCategoryLv1() != null && !item.getCategoryLv1().isEmpty())
                .collect(Collectors.groupingBy(UserPurchaseBehavior::getCategoryLv1));

        List<LinkedHashMap<String, Object>> insights = new java.util.ArrayList<>();

        for (Map.Entry<String, List<UserPurchaseBehavior>> entry : categoryGroup.entrySet()) {
            String category = entry.getKey();
            List<UserPurchaseBehavior> groupList = entry.getValue();

            LinkedHashMap<String, Object> insight = new LinkedHashMap<>();
            insight.put("categoryName", category);

            long orderCount = groupList.size();
            insight.put("orderCount", orderCount);

            BigDecimal totalAmount = groupList.stream()
                    .map(item -> item.getTotalAmount() != null ? item.getTotalAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            insight.put("totalAmount", totalAmount.setScale(2, RoundingMode.HALF_UP));

            BigDecimal avgPrice = orderCount > 0
                    ? totalAmount.divide(new BigDecimal(orderCount), 2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;
            insight.put("averagePrice", avgPrice);

            int totalQuantity = groupList.stream()
                    .mapToInt(item -> item.getPurchaseQuantity() != null ? item.getPurchaseQuantity() : 0)
                    .sum();
            BigDecimal avgQuantity = orderCount > 0
                    ? new BigDecimal(totalQuantity).divide(new BigDecimal(orderCount), 2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;
            insight.put("averageQuantity", avgQuantity);

            double avgNegativeReviewRate = groupList.stream()
                    .filter(item -> item.getNegativeReviewRate() != null)
                    .mapToDouble(item -> item.getNegativeReviewRate().doubleValue())
                    .average()
                    .orElse(0.0);
            insight.put("avgNegativeReviewRate", Math.round(avgNegativeReviewRate * 10000.0) / 10000.0);

            List<String> suggestions = new java.util.ArrayList<>();

            if (orderCount < list.size() * 0.05 && avgPrice.compareTo(new BigDecimal("1000")) > 0) {
                suggestions.add("该品类购买频次低但客单价高，建议开展分期支付促销活动");
                suggestions.add("可考虑推出会员专享优惠，提升复购率");
            }

            if (avgNegativeReviewRate > 0.1) {
                suggestions.add("差评率较高，建议优化产品质量或售后服务");
                suggestions.add("可考虑替换供应商或加强品控管理");
            }

            if (avgPrice.compareTo(new BigDecimal("500")) < 0 && orderCount > list.size() * 0.1) {
                suggestions.add("高频低价品类，适合做引流和捆绑销售");
                suggestions.add("可设计组合套餐提升客单价");
            }

            if (avgPrice.compareTo(new BigDecimal("2000")) > 0) {
                suggestions.add("高客单价品类，建议提供增值服务（如延保、安装）");
                suggestions.add("可开展预售或定金膨胀活动");
            }

            insight.put("suggestions", suggestions);
            insights.add(insight);
        }

        insights.sort((a, b) -> ((BigDecimal) b.get("totalAmount")).compareTo((BigDecimal) a.get("totalAmount")));

        data.put("insights", insights);

        return data;
    }




    /**
     * 查询售后漏斗分析
     *
     * @return 结果
     */
    @Override
    public LinkedHashMap<String, Object> queryAfterSalesFunnel() {
        List<UserPurchaseBehavior> list = this.list();

        if (list == null || list.isEmpty()) {
            return new LinkedHashMap<>();
        }

        LinkedHashMap<String, Object> result = new LinkedHashMap<>();

        result.put("returnFunnelOverview", analyzeReturnFunnelOverview(list));
        result.put("returnReasonAnalysis", analyzeReturnReasons(list));
        result.put("returnReasonByCategory", analyzeReturnReasonByCategory(list));
        result.put("returnReasonByBrand", analyzeReturnReasonByBrand(list));
        result.put("highRiskProducts", identifyHighRiskProducts(list));
        result.put("returnPatterns", analyzeReturnPatterns(list));

        return result;
    }

    private LinkedHashMap<String, Object> analyzeReturnFunnelOverview(List<UserPurchaseBehavior> list) {
        LinkedHashMap<String, Object> data = new LinkedHashMap<>();

        long totalOrders = list.size();
        long returnOrders = list.stream()
                .filter(item -> "是".equals(item.getIsReturn()))
                .count();
        long noReturnOrders = totalOrders - returnOrders;

        BigDecimal returnRate = totalOrders > 0
                ? new BigDecimal(returnOrders).divide(new BigDecimal(totalOrders), 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"))
                : BigDecimal.ZERO;

        data.put("totalOrders", totalOrders);
        data.put("returnOrders", returnOrders);
        data.put("noReturnOrders", noReturnOrders);
        data.put("returnRate", returnRate.setScale(2, RoundingMode.HALF_UP));

        Map<String, Long> returnStatusDistribution = new java.util.HashMap<>();
        returnStatusDistribution.put("未退货", noReturnOrders);
        returnStatusDistribution.put("已退货", returnOrders);
        data.put("returnStatusDistribution", returnStatusDistribution);

        BigDecimal returnAmount = list.stream()
                .filter(item -> "是".equals(item.getIsReturn()))
                .map(item -> item.getTotalAmount() != null ? item.getTotalAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalAmount = list.stream()
                .map(item -> item.getTotalAmount() != null ? item.getTotalAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        data.put("returnAmount", returnAmount.setScale(2, RoundingMode.HALF_UP));
        data.put("totalAmount", totalAmount.setScale(2, RoundingMode.HALF_UP));

        BigDecimal returnAmountRatio = totalAmount.compareTo(BigDecimal.ZERO) > 0
                ? returnAmount.divide(totalAmount, 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"))
                : BigDecimal.ZERO;
        data.put("returnAmountRatio", returnAmountRatio.setScale(2, RoundingMode.HALF_UP));

        return data;
    }

    private LinkedHashMap<String, Object> analyzeReturnReasons(List<UserPurchaseBehavior> list) {
        LinkedHashMap<String, Object> data = new LinkedHashMap<>();

        List<UserPurchaseBehavior> returnList = list.stream()
                .filter(item -> "是".equals(item.getIsReturn())
                        && item.getReturnReason() != null
                        && !item.getReturnReason().isEmpty())
                .collect(Collectors.toList());

        long totalReturnOrders = returnList.size();

        Map<String, Long> reasonCountMap = returnList.stream()
                .collect(Collectors.groupingBy(UserPurchaseBehavior::getReturnReason, Collectors.counting()));

        List<LinkedHashMap<String, Object>> reasonStats = reasonCountMap.entrySet().stream()
                .map(entry -> {
                    LinkedHashMap<String, Object> reason = new LinkedHashMap<>();
                    String returnReason = entry.getKey();
                    reason.put("returnReason", returnReason);
                    reason.put("count", entry.getValue());

                    BigDecimal percentage = totalReturnOrders > 0
                            ? new BigDecimal(entry.getValue()).divide(new BigDecimal(totalReturnOrders), 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"))
                            : BigDecimal.ZERO;
                    reason.put("percentage", percentage.setScale(2, RoundingMode.HALF_UP));

                    List<UserPurchaseBehavior> reasonOrders = returnList.stream()
                            .filter(item -> returnReason.equals(item.getReturnReason()))
                            .collect(Collectors.toList());

                    BigDecimal totalAmount = reasonOrders.stream()
                            .map(item -> item.getTotalAmount() != null ? item.getTotalAmount() : BigDecimal.ZERO)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    reason.put("totalAmount", totalAmount.setScale(2, RoundingMode.HALF_UP));

                    double avgNegativeReviewRate = reasonOrders.stream()
                            .filter(item -> item.getNegativeReviewRate() != null)
                            .mapToDouble(item -> item.getNegativeReviewRate().doubleValue())
                            .average()
                            .orElse(0.0);
                    reason.put("avgNegativeReviewRate", Math.round(avgNegativeReviewRate * 10000.0) / 10000.0);

                    return reason;
                })
                .sorted((a, b) -> ((Long) b.get("count")).compareTo((Long) a.get("count")))
                .collect(Collectors.toList());

        data.put("reasonStats", reasonStats);
        data.put("totalReturnOrders", totalReturnOrders);

        List<LinkedHashMap<String, Object>> topReasons = reasonStats.stream()
                .limit(10)
                .collect(Collectors.toList());
        data.put("topReasons", topReasons);

        Map<String, Object> wordCloudData = new java.util.HashMap<>();
        for (LinkedHashMap<String, Object> reason : reasonStats) {
            wordCloudData.put((String) reason.get("returnReason"), reason.get("count"));
        }
        data.put("wordCloudData", wordCloudData);

        return data;
    }

    private LinkedHashMap<String, Object> analyzeReturnReasonByCategory(List<UserPurchaseBehavior> list) {
        LinkedHashMap<String, Object> data = new LinkedHashMap<>();

        List<UserPurchaseBehavior> returnList = list.stream()
                .filter(item -> "是".equals(item.getIsReturn())
                        && item.getReturnReason() != null
                        && !item.getReturnReason().isEmpty()
                        && item.getCategoryLv1() != null
                        && !item.getCategoryLv1().isEmpty())
                .collect(Collectors.toList());

        Map<String, Map<String, Long>> categoryReasonMap = returnList.stream()
                .collect(Collectors.groupingBy(
                        UserPurchaseBehavior::getCategoryLv1,
                        Collectors.groupingBy(UserPurchaseBehavior::getReturnReason, Collectors.counting())
                ));

        List<LinkedHashMap<String, Object>> categoryReasonStats = new java.util.ArrayList<>();

        for (Map.Entry<String, Map<String, Long>> categoryEntry : categoryReasonMap.entrySet()) {
            String category = categoryEntry.getKey();
            Map<String, Long> reasonMap = categoryEntry.getValue();

            long categoryReturnCount = reasonMap.values().stream().mapToLong(Long::longValue).sum();

            for (Map.Entry<String, Long> reasonEntry : reasonMap.entrySet()) {
                LinkedHashMap<String, Object> stats = new LinkedHashMap<>();
                stats.put("category", category);
                stats.put("returnReason", reasonEntry.getKey());
                stats.put("count", reasonEntry.getValue());

                BigDecimal percentage = categoryReturnCount > 0
                        ? new BigDecimal(reasonEntry.getValue()).divide(new BigDecimal(categoryReturnCount), 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"))
                        : BigDecimal.ZERO;
                stats.put("percentage", percentage.setScale(2, RoundingMode.HALF_UP));

                categoryReasonStats.add(stats);
            }
        }

        categoryReasonStats.sort((a, b) -> {
            int categoryCompare = ((String) a.get("category")).compareTo((String) b.get("category"));
            if (categoryCompare != 0) return categoryCompare;
            return ((Long) b.get("count")).compareTo((Long) a.get("count"));
        });

        data.put("categoryReasonStats", categoryReasonStats);

        Map<String, List<LinkedHashMap<String, Object>>> groupedByCategory = categoryReasonStats.stream()
                .collect(Collectors.groupingBy(
                        item -> (String) item.get("category"),
                        Collectors.toList()
                ));

        List<LinkedHashMap<String, Object>> categorySummary = groupedByCategory.entrySet().stream()
                .map(entry -> {
                    LinkedHashMap<String, Object> summary = new LinkedHashMap<>();
                    String category = entry.getKey();
                    List<LinkedHashMap<String, Object>> reasons = entry.getValue();

                    summary.put("category", category);
                    summary.put("totalReturnCount", reasons.stream().mapToLong(r -> (Long) r.get("count")).sum());

                    List<String> topReasons = reasons.stream()
                            .sorted((a, b) -> ((Long) b.get("count")).compareTo((Long) a.get("count")))
                            .limit(3)
                            .map(r -> (String) r.get("returnReason"))
                            .collect(Collectors.toList());
                    summary.put("topReturnReasons", topReasons);

                    return summary;
                })
                .sorted((a, b) -> ((Long) b.get("totalReturnCount")).compareTo((Long) a.get("totalReturnCount")))
                .collect(Collectors.toList());

        data.put("categorySummary", categorySummary);

        return data;
    }

    private LinkedHashMap<String, Object> analyzeReturnReasonByBrand(List<UserPurchaseBehavior> list) {
        LinkedHashMap<String, Object> data = new LinkedHashMap<>();

        List<UserPurchaseBehavior> returnList = list.stream()
                .filter(item -> "是".equals(item.getIsReturn())
                        && item.getReturnReason() != null
                        && !item.getReturnReason().isEmpty()
                        && item.getBrand() != null
                        && !item.getBrand().isEmpty())
                .collect(Collectors.toList());

        Map<String, Map<String, Long>> brandReasonMap = returnList.stream()
                .collect(Collectors.groupingBy(
                        UserPurchaseBehavior::getBrand,
                        Collectors.groupingBy(UserPurchaseBehavior::getReturnReason, Collectors.counting())
                ));

        List<LinkedHashMap<String, Object>> brandReturnStats = brandReasonMap.entrySet().stream()
                .map(entry -> {
                    String brand = entry.getKey();
                    Map<String, Long> reasonMap = entry.getValue();

                    long brandReturnCount = reasonMap.values().stream().mapToLong(Long::longValue).sum();

                    LinkedHashMap<String, Object> brandStats = new LinkedHashMap<>();
                    brandStats.put("brandName", brand);
                    brandStats.put("totalReturnCount", brandReturnCount);

                    List<LinkedHashMap<String, Object>> reasonDetails = reasonMap.entrySet().stream()
                            .map(reasonEntry -> {
                                LinkedHashMap<String, Object> reason = new LinkedHashMap<>();
                                reason.put("returnReason", reasonEntry.getKey());
                                reason.put("count", reasonEntry.getValue());

                                BigDecimal percentage = brandReturnCount > 0
                                        ? new BigDecimal(reasonEntry.getValue()).divide(new BigDecimal(brandReturnCount), 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"))
                                        : BigDecimal.ZERO;
                                reason.put("percentage", percentage.setScale(2, RoundingMode.HALF_UP));

                                return reason;
                            })
                            .sorted((a, b) -> ((Long) b.get("count")).compareTo((Long) a.get("count")))
                            .collect(Collectors.toList());

                    brandStats.put("reasonDetails", reasonDetails);

                    List<String> topReasons = reasonDetails.stream()
                            .limit(3)
                            .map(r -> (String) r.get("returnReason"))
                            .collect(Collectors.toList());
                    brandStats.put("topReturnReasons", topReasons);

                    return brandStats;
                })
                .sorted((a, b) -> ((Long) b.get("totalReturnCount")).compareTo((Long) a.get("totalReturnCount")))
                .collect(Collectors.toList());

        data.put("brandReturnStats", brandReturnStats);

        List<LinkedHashMap<String, Object>> highReturnBrands = brandReturnStats.stream()
                .limit(10)
                .collect(Collectors.toList());
        data.put("highReturnBrands", highReturnBrands);

        return data;
    }

    private LinkedHashMap<String, Object> identifyHighRiskProducts(List<UserPurchaseBehavior> list) {
        LinkedHashMap<String, Object> data = new LinkedHashMap<>();

        Map<String, List<UserPurchaseBehavior>> productGroup = list.stream()
                .filter(item -> item.getProductId() != null && !item.getProductId().isEmpty())
                .collect(Collectors.groupingBy(UserPurchaseBehavior::getProductId));

        List<LinkedHashMap<String, Object>> highRiskProducts = productGroup.entrySet().stream()
                .map(entry -> {
                    String productId = entry.getKey();
                    List<UserPurchaseBehavior> productOrders = entry.getValue();

                    long totalOrders = productOrders.size();
                    long returnOrders = productOrders.stream()
                            .filter(item -> "是".equals(item.getIsReturn()))
                            .count();

                    if (returnOrders == 0) {
                        return null;
                    }

                    BigDecimal returnRate = new BigDecimal(returnOrders)
                            .divide(new BigDecimal(totalOrders), 4, RoundingMode.HALF_UP)
                            .multiply(new BigDecimal("100"));

                    if (returnRate.compareTo(new BigDecimal("20")) < 0) {
                        return null;
                    }

                    LinkedHashMap<String, Object> product = new LinkedHashMap<>();
                    product.put("productId", productId);

                    String productName = productOrders.stream()
                            .map(UserPurchaseBehavior::getProductName)
                            .filter(name -> name != null && !name.isEmpty())
                            .findFirst()
                            .orElse("未知商品");
                    product.put("productName", productName);

                    String brand = productOrders.stream()
                            .map(UserPurchaseBehavior::getBrand)
                            .filter(b -> b != null && !b.isEmpty())
                            .findFirst()
                            .orElse("未知品牌");
                    product.put("brand", brand);

                    String category = productOrders.stream()
                            .map(UserPurchaseBehavior::getCategoryLv1)
                            .filter(c -> c != null && !c.isEmpty())
                            .findFirst()
                            .orElse("未知分类");
                    product.put("category", category);

                    product.put("totalOrders", totalOrders);
                    product.put("returnOrders", returnOrders);
                    product.put("returnRate", returnRate.setScale(2, RoundingMode.HALF_UP));

                    List<String> returnReasons = productOrders.stream()
                            .filter(item -> "是".equals(item.getIsReturn())
                                    && item.getReturnReason() != null
                                    && !item.getReturnReason().isEmpty())
                            .map(UserPurchaseBehavior::getReturnReason)
                            .collect(Collectors.toList());

                    Map<String, Long> reasonCount = returnReasons.stream()
                            .collect(Collectors.groupingBy(reason -> reason, Collectors.counting()));

                    List<Map.Entry<String, Long>> topReasons = reasonCount.entrySet().stream()
                            .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                            .limit(3)
                            .collect(Collectors.toList());

                    product.put("topReturnReasons", topReasons.stream()
                            .map(e -> e.getKey() + "(" + e.getValue() + "次)")
                            .collect(Collectors.toList()));

                    double avgNegativeReviewRate = productOrders.stream()
                            .filter(item -> item.getNegativeReviewRate() != null)
                            .mapToDouble(item -> item.getNegativeReviewRate().doubleValue())
                            .average()
                            .orElse(0.0);
                    product.put("avgNegativeReviewRate", Math.round(avgNegativeReviewRate * 10000.0) / 10000.0);

                    BigDecimal totalAmount = productOrders.stream()
                            .map(item -> item.getTotalAmount() != null ? item.getTotalAmount() : BigDecimal.ZERO)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    product.put("totalAmount", totalAmount.setScale(2, RoundingMode.HALF_UP));

                    return product;
                })
                .filter(item -> item != null)
                .sorted((a, b) -> ((BigDecimal) b.get("returnRate")).compareTo((BigDecimal) a.get("returnRate")))
                .limit(20)
                .collect(Collectors.toList());

        data.put("highRiskProducts", highRiskProducts);

        long criticalRiskCount = highRiskProducts.stream()
                .filter(item -> ((BigDecimal) item.get("returnRate")).compareTo(new BigDecimal("50")) >= 0)
                .count();
        data.put("criticalRiskCount", criticalRiskCount);

        long highRiskCount = highRiskProducts.stream()
                .filter(item -> ((BigDecimal) item.get("returnRate")).compareTo(new BigDecimal("30")) >= 0
                        && ((BigDecimal) item.get("returnRate")).compareTo(new BigDecimal("50")) < 0)
                .count();
        data.put("highRiskCount", highRiskCount);

        long mediumRiskCount = highRiskProducts.stream()
                .filter(item -> ((BigDecimal) item.get("returnRate")).compareTo(new BigDecimal("20")) >= 0
                        && ((BigDecimal) item.get("returnRate")).compareTo(new BigDecimal("30")) < 0)
                .count();
        data.put("mediumRiskCount", mediumRiskCount);

        return data;
    }

    private LinkedHashMap<String, Object> analyzeReturnPatterns(List<UserPurchaseBehavior> list) {
        LinkedHashMap<String, Object> data = new LinkedHashMap<>();

        List<UserPurchaseBehavior> returnList = list.stream()
                .filter(item -> "是".equals(item.getIsReturn()))
                .collect(Collectors.toList());

        if (returnList.isEmpty()) {
            data.put("message", "暂无退货数据");
            return data;
        }

        Map<String, Long> cityLevelReturnMap = returnList.stream()
                .filter(item -> item.getCityLevel() != null && !item.getCityLevel().isEmpty())
                .collect(Collectors.groupingBy(UserPurchaseBehavior::getCityLevel, Collectors.counting()));
        data.put("cityLevelReturnDistribution", cityLevelReturnMap);

        Map<String, Long> genderReturnMap = returnList.stream()
                .filter(item -> item.getGender() != null && !item.getGender().isEmpty())
                .collect(Collectors.groupingBy(UserPurchaseBehavior::getGender, Collectors.counting()));
        data.put("genderReturnDistribution", genderReturnMap);

        Map<String, Long> ageRangeReturnMap = returnList.stream()
                .filter(item -> item.getAgeRange() != null && !item.getAgeRange().isEmpty())
                .collect(Collectors.groupingBy(UserPurchaseBehavior::getAgeRange, Collectors.counting()));
        data.put("ageRangeReturnDistribution", ageRangeReturnMap);

        Map<String, Long> channelReturnMap = returnList.stream()
                .filter(item -> item.getPurchaseChannel() != null && !item.getPurchaseChannel().isEmpty())
                .collect(Collectors.groupingBy(UserPurchaseBehavior::getPurchaseChannel, Collectors.counting()));
        data.put("channelReturnDistribution", channelReturnMap);

        Map<String, Long> timeSlotReturnMap = returnList.stream()
                .filter(item -> item.getPurchaseTimeSlot() != null && !item.getPurchaseTimeSlot().isEmpty())
                .collect(Collectors.groupingBy(UserPurchaseBehavior::getPurchaseTimeSlot, Collectors.counting()));
        data.put("timeSlotReturnDistribution", timeSlotReturnMap);

        Map<String, Long> logisticsReturnMap = returnList.stream()
                .filter(item -> item.getLogisticsMethod() != null && !item.getLogisticsMethod().isEmpty())
                .collect(Collectors.groupingBy(UserPurchaseBehavior::getLogisticsMethod, Collectors.counting()));
        data.put("logisticsReturnDistribution", logisticsReturnMap);

        double avgLogisticsDurationForReturns = returnList.stream()
                .filter(item -> item.getLogisticsDuration() != null)
                .mapToInt(UserPurchaseBehavior::getLogisticsDuration)
                .average()
                .orElse(0.0);

        double avgLogisticsDurationForAll = list.stream()
                .filter(item -> item.getLogisticsDuration() != null)
                .mapToInt(UserPurchaseBehavior::getLogisticsDuration)
                .average()
                .orElse(0.0);

        data.put("avgLogisticsDurationForReturns", Math.round(avgLogisticsDurationForReturns * 100.0) / 100.0);
        data.put("avgLogisticsDurationForAll", Math.round(avgLogisticsDurationForAll * 100.0) / 100.0);

        Map<String, Object> returnReasonClusters = new java.util.HashMap<>();

        List<String> qualityIssues = java.util.Arrays.asList("质量问题", "破损", "瑕疵", "损坏", "故障", " defective");
        List<String> descriptionMismatch = java.util.Arrays.asList("描述不符", "与图片不符", "尺寸不符", "颜色不符", "规格不符");
        List<String> logisticsIssues = java.util.Arrays.asList("物流慢", "包装破损", "配送错误", "延迟");
        List<String> subjectiveReasons = java.util.Arrays.asList("不喜欢", "不想要", "买错了", "改变主意");

        long qualityCount = returnList.stream()
                .filter(item -> item.getReturnReason() != null && qualityIssues.stream()
                        .anyMatch(keyword -> item.getReturnReason().contains(keyword)))
                .count();

        long descriptionCount = returnList.stream()
                .filter(item -> item.getReturnReason() != null && descriptionMismatch.stream()
                        .anyMatch(keyword -> item.getReturnReason().contains(keyword)))
                .count();

        long logisticsCount = returnList.stream()
                .filter(item -> item.getReturnReason() != null && logisticsIssues.stream()
                        .anyMatch(keyword -> item.getReturnReason().contains(keyword)))
                .count();

        long subjectiveCount = returnList.stream()
                .filter(item -> item.getReturnReason() != null && subjectiveReasons.stream()
                        .anyMatch(keyword -> item.getReturnReason().contains(keyword)))
                .count();

        long otherCount = returnList.size() - qualityCount - descriptionCount - logisticsCount - subjectiveCount;

        returnReasonClusters.put("qualityIssues", qualityCount);
        returnReasonClusters.put("descriptionMismatch", descriptionCount);
        returnReasonClusters.put("logisticsIssues", logisticsCount);
        returnReasonClusters.put("subjectiveReasons", subjectiveCount);
        returnReasonClusters.put("other", otherCount);

        data.put("returnReasonClusters", returnReasonClusters);

        return data;
    }
}
