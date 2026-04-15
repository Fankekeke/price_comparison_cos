package com.fank.f1k2.business.entity.vo;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 人口统计学分布统计VO
 *
 * @author FanK fan1ke2ke@gmail.com（悲伤的橘子树）
 */
@Data
public class DemographicsStatsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 年龄段
     */
    private String ageRange;

    /**
     * 性别
     */
    private String gender;

    /**
     * 职业
     */
    private String occupation;

    /**
     * 购买数量
     */
    private Integer purchaseQuantity;

    /**
     * 客单价
     */
    private BigDecimal averagePrice;

    /**
     * 订单数
     */
    private Long orderCount;

    /**
     * 总消费金额
     */
    private BigDecimal totalAmount;
}