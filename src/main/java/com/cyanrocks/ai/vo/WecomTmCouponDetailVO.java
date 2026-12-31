package com.cyanrocks.ai.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 天猫消费券详情VO（按ID查询）
 * @author yangshihao
 */
@Data
@ApiModel(description = "天猫消费券详情VO")
public class WecomTmCouponDetailVO {

    @ApiModelProperty(value = "券名称")
    private String couponName;

    @ApiModelProperty(value = "推广方式")
    private String promotionType;

    @ApiModelProperty(value = "使用方法")
    private String couponUsage;

    @ApiModelProperty(value = "开始时间")
    private LocalDateTime startTime;

    @ApiModelProperty(value = "结束时间")
    private LocalDateTime endTime;

    @ApiModelProperty(value = "推广链接")
    private String promotionLink;
}
