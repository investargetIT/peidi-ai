package com.cyanrocks.ai.vo.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 天猫消费券发放请求参数
 * @author yangshihao
 */
@Data
@ApiModel(description = "天猫消费券发放请求参数")
public class WecomTmCouponIssueReq {

    @ApiModelProperty(value = "券ID（业务编号）", required = true)
    private String couponId;

    @ApiModelProperty(value = "发放数量", required = true)
    private Integer count;
}
