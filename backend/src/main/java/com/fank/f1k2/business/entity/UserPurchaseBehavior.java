package com.fank.f1k2.business.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;

/**
 * 商品记录表
 *
 * @author FanK fan1ke2ke@gmail.com（悲伤的橘子树）
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class UserPurchaseBehavior implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
    * 主键ID
    */
    @TableId(type = IdType.AUTO)
    private Integer id;


    /**
     * 商品ID_ID
     */
    private String productId;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * 商品品牌
     */
    private String brand;

    /**
     * 商品规格
     */
    private String specifications;

    /**
     * 商品一级分类
     */
    private String categoryLv1;

    /**
     * 商品二级分类
     */
    private String categoryLv2;

    /**
     * 商品单价
     */
    private BigDecimal unitPrice;

    /**
     * 商品库存状态
     */
    private String inventoryStatus;

    /**
     * 商品差评率
     */
    private BigDecimal negativeReviewRate;

    /**
     * 性别 (F/M)
     */
    private String gender;

    /**
     * 年龄段
     */
    private String ageRange;

    /**
     * 职业
     */
    private String occupation;

    /**
     * 城市分类
     */
    private String cityCategory;

    /**
     * 在当前城市居住年限
     */
    private String stayDuration;

    /**
     * 婚姻状况 (0:未婚, 1:已婚)
     */
    private Boolean maritalStatus;

    /**
     * 城市等级
     */
    private String cityLevel;

    /**
     * 居住城市
     */
    private String residenceCity;

    /**
     * 购买日期
     */
    private String purchaseDate;

    /**
     * 消费时段
     */
    private String purchaseTimeSlot;

    /**
     * 支付方式
     */
    private String paymentMethod;

    /**
     * 购买渠道
     */
    private String purchaseChannel;

    /**
     * 是否参与促销
     */
    private String isPromotion;

    /**
     * 购买数量
     */
    private Integer purchaseQuantity;

    /**
     * 购买累计金额
     */
    private BigDecimal totalAmount;

    /**
     * 支付优惠金额
     */
    private BigDecimal discountAmount;

    /**
     * 消费季节
     */
    private String consumptionSeason;

    /**
     * 会员等级
     */
    private String memberLevel;

    /**
     * 会员积分
     */
    private Integer memberPoints;

    /**
     * 客户忠诚度（星级）
     */
    private Integer customerLoyalty;

    /**
     * 用户复购周期（天）
     */
    private Integer repurchaseCycle;

    /**
     * 营销触达方式
     */
    private String marketingMethod;

    /**
     * 生活用品购买次数
     */
    private Integer buyCountDaily;

    /**
     * 食品饮品购买次数
     */
    private Integer buyCountFood;

    /**
     * 工具类购买次数
     */
    private Integer buyCountTools;

    /**
     * 服饰鞋包购买次数
     */
    private Integer buyCountApparel;

    /**
     * 家电家居购买次数
     */
    private Integer buyCountHome;

    /**
     * 美妆个护购买次数
     */
    private Integer buyCountBeauty;

    /**
     * 母婴用品购买次数
     */
    private Integer buyCountBaby;

    /**
     * 数码产品购买次数
     */
    private Integer buyCountDigital;

    /**
     * 物流方式
     */
    private String logisticsMethod;

    /**
     * 物流时效(天)
     */
    private Integer logisticsDuration;

    /**
     * 是否退换货
     */
    private String isReturn;

    /**
     * 退换货原因
     */
    private String returnReason;


}
