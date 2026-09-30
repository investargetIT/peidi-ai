package com.cyanrocks.ai.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 天猫消费券剩余库存VO
 * @author yangshihao
 */
@Data
@ApiModel(description = "天猫消费券剩余库存VO")
public class WecomTmCouponStockVO {

    @ApiModelProperty(value = "券ID（业务编号）")
    private String couponId;

    @ApiModelProperty(value = "剩余未发放数量")
    private Integer count;
}
