package com.cyanrocks.ai.vo;

import lombok.Data;

/**
 * 天猫消费券使用方法VO
 * @author yangshihao
 */
@Data
public class WecomTmCouponUsageVO {

    /**
     * 券ID（业务编号）
     */
    private String couponId;

    /**
     * 使用方法
     */
    private String couponUsage;
}
