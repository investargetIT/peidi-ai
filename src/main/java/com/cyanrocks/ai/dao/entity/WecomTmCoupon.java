package com.cyanrocks.ai.dao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 企业微信天猫消费券实体类
 * @author yangshihao
 */
@Entity
@Table(name = "wecom_tm_coupon")
@Data
@TableName("wecom_tm_coupon")
public class WecomTmCoupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY, generator = "JDBC")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 是否删除：0-否，1-是
     */
    @Column(name = "is_del", nullable = false)
    @TableField("is_del")
    @TableLogic
    private Integer isDel = 0;

    /**
     * 创建时间
     */
    @Column(name = "created_at", nullable = false)
    @TableField("created_at")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @Column(name = "updated_at", nullable = false)
    @TableField("updated_at")
    private LocalDateTime updatedAt;

    /**
     * 排序
     */
    @Column(name = "sort_order")
    @TableField("sort_order")
    private Integer sortOrder = 0;

    /**
     * 券ID（业务编号）
     */
    @Column(name = "coupon_id", nullable = false, length = 64)
    @TableField("coupon_id")
    private String couponId;

    /**
     * 券名称
     */
    @Column(name = "coupon_name", nullable = false, length = 255)
    @TableField("coupon_name")
    private String couponName;

    /**
     * 推广方式
     */
    @Column(name = "promotion_type", nullable = false, length = 50)
    @TableField("promotion_type")
    private String promotionType;

    /**
     * 优惠详情
     */
    @Column(name = "discount_detail", columnDefinition = "TEXT")
    @TableField("discount_detail")
    private String discountDetail;

    /**
     * 使用方法
     */
    @Column(name = "coupon_usage", nullable = false, length = 100)
    @TableField("coupon_usage")
    private String couponUsage;

    /**
     * 领取时间
     */
    @Column(name = "receive_time")
    @TableField("receive_time")
    private LocalDateTime receiveTime;

    /**
     * 使用时间
     */
    @Column(name = "use_time")
    @TableField("use_time")
    private LocalDateTime useTime;

    /**
     * 开始时间
     */
    @Column(name = "start_time")
    @TableField("start_time")
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    @Column(name = "end_time")
    @TableField("end_time")
    private LocalDateTime endTime;

    /**
     * 推广链接
     */
    @Column(name = "promotion_link", length = 500)
    @TableField("promotion_link")
    private String promotionLink;

    /**
     * 是否发放：0-否，1-是
     */
    @Column(name = "is_issued", nullable = false)
    @TableField("is_issued")
    private Integer isIssued = 0;
}
