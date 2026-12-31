package com.cyanrocks.ai.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 天猫消费券使用方法VO
 * @author yangshihao
 */
@Data
@ApiModel(description = "天猫消费券使用方法VO")
public class WecomTmCouponUsageVO {

    @ApiModelProperty(value = "券ID（业务编号）")
    private String couponId;

    @ApiModelProperty(value = "券名称")
    private String couponName;

    @ApiModelProperty(value = "使用方法")
    private String couponUsage;

    @ApiModelProperty(value = "开始时间")
    private LocalDateTime startTime;

    @ApiModelProperty(value = "结束时间")
    private LocalDateTime endTime;

    @ApiModelProperty(value = "剩余未发放数量")
    private Integer count;
}
