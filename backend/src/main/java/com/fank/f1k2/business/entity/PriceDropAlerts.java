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
 * 用户降价提醒设置表
 *
 * @author FanK fan1ke2ke@gmail.com（悲伤的橘子树）
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class PriceDropAlerts implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
    * 主键ID
    */
    @TableId(type = IdType.AUTO)
    private Integer id;


    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 商品ID
     */
    private String productId;

    /**
     * 设置提醒时的初始价格
     */
    private BigDecimal initialPrice;

    /**
     * 期望降价到的目标价格 (若为空则代表有降价就提醒)
     */
    private BigDecimal thresholdPrice;

    /**
     * 提醒渠道
     */
    private String alertChannel;

    /**
     * 是否开启提醒 (0:关闭, 1:开启)
     */
    private Boolean isActive;

    /**
     * 最近一次通知时间
     */
    private String lastNotifiedAt;

    /**
     * 创建时间
     */
    private String createdAt;


}
