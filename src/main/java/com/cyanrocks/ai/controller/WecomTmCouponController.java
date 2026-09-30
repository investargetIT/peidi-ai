package com.cyanrocks.ai.controller;

import com.cyanrocks.ai.dao.entity.WecomTmCoupon;
import com.cyanrocks.ai.service.WecomTmCouponService;
import com.cyanrocks.ai.vo.WecomTmCouponDetailVO;
import com.cyanrocks.ai.vo.WecomTmCouponStockVO;
import com.cyanrocks.ai.vo.WecomTmCouponUsageVO;
import com.cyanrocks.ai.vo.request.WecomTmCouponIssueReq;
import com.cyanrocks.ai.vo.response.GenericResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 企业微信天猫消费券管理控制器
 * @author yangshihao
 */
@Slf4j
@RestController
@RequestMapping("/ai/wecom/tm-coupon")
@Api(tags = {"企业微信天猫消费券管理接口"})
@CrossOrigin(origins = "*")
public class WecomTmCouponController {

    @Autowired
    private WecomTmCouponService wecomTmCouponService;

    /**
     * 新增天猫消费券
     */
    @PostMapping("/add")
    @ApiOperation(value = "新增天猫消费券")
    public GenericResponse<WecomTmCoupon> add(@RequestBody WecomTmCoupon coupon) {
        try {
            // 参数校验
            if (StringUtils.isBlank(coupon.getCouponId())) {
                return GenericResponse.error("券ID(couponId)不能为空", (WecomTmCoupon) null);
            }
            if (StringUtils.isBlank(coupon.getCouponName())) {
                return GenericResponse.error("券名称(couponName)不能为空", (WecomTmCoupon) null);
            }
            if (StringUtils.isBlank(coupon.getPromotionType())) {
                return GenericResponse.error("推广方式(promotionType)不能为空", (WecomTmCoupon) null);
            }
            if (coupon.getCouponId().length() > 64) {
                return GenericResponse.error("券ID(couponId)长度不能超过64", (WecomTmCoupon) null);
            }
            if (coupon.getPromotionType().length() > 50) {
                return GenericResponse.error("推广方式(promotionType)长度不能超过50", (WecomTmCoupon) null);
            }
            if (StringUtils.isBlank(coupon.getCouponUsage())) {
                return GenericResponse.error("使用方法(couponUsage)不能为空", (WecomTmCoupon) null);
            }
            if (coupon.getCouponUsage().length() > 100) {
                return GenericResponse.error("使用方法(couponUsage)长度不能超过100", (WecomTmCoupon) null);
            }
            if (coupon.getReceiveTime() == null) {
                return GenericResponse.error("领取时间(receiveTime)不能为空", (WecomTmCoupon) null);
            }
            if (coupon.getStartTime() == null) {
                return GenericResponse.error("开始时间(startTime)不能为空", (WecomTmCoupon) null);
            }
            if (coupon.getEndTime() == null) {
                return GenericResponse.error("结束时间(endTime)不能为空", (WecomTmCoupon) null);
            }
            if (coupon.getPromotionLink() != null && coupon.getPromotionLink().length() > 500) {
                return GenericResponse.error("推广链接(promotionLink)长度不能超过500", (WecomTmCoupon) null);
            }

            WecomTmCoupon result = wecomTmCouponService.insert(coupon);
            if (result != null) {
                return GenericResponse.success(result);
            }
            return GenericResponse.error("新增失败", (WecomTmCoupon) null);
        } catch (Exception e) {
            log.error("新增天猫消费券失败", e);
            return GenericResponse.error("新增失败: " + e.getMessage(), (WecomTmCoupon) null);
        }
    }

    /**
     * 查询券ID及使用方法（按券ID分组）
     */
    @GetMapping("/list-usage")
    @ApiOperation(value = "查询券ID及使用方法")
    public GenericResponse<List<WecomTmCouponUsageVO>> listUsage() {
        try {
            List<WecomTmCouponUsageVO> result = wecomTmCouponService.listUsage();
            return GenericResponse.success(result);
        } catch (Exception e) {
            log.error("查询券使用方法失败", e);
            return GenericResponse.error("查询失败: " + e.getMessage(), (List<WecomTmCouponUsageVO>) null);
        }
    }

    /**
     * 查询券剩余库存（按券ID分组统计未发放数量）
     */
    @GetMapping("/stock")
    @ApiOperation(value = "查询券剩余库存（按券ID分组统计未发放数量）")
    public GenericResponse<List<WecomTmCouponStockVO>> listStock() {
        try {
            List<WecomTmCouponStockVO> result = wecomTmCouponService.listStock();
            return GenericResponse.success(result);
        } catch (Exception e) {
            log.error("查询券剩余库存失败", e);
            return GenericResponse.error("查询失败: " + e.getMessage(), (List<WecomTmCouponStockVO>) null);
        }
    }

    /**
     * 发放消费券：按券ID+数量锁定未发放数据并置为已发放
     */
    @PostMapping("/issue")
    @ApiOperation(value = "发放消费券（锁定未发放数据并置为已发放）")
    public GenericResponse<List<WecomTmCouponDetailVO>> issue(@RequestBody WecomTmCouponIssueReq req) {
        try {
            if (StringUtils.isBlank(req.getCouponId())) {
                return GenericResponse.error("券ID(couponId)不能为空", (List<WecomTmCouponDetailVO>) null);
            }
            if (req.getCount() == null || req.getCount() <= 0) {
                return GenericResponse.error("数量(count)必须大于0", (List<WecomTmCouponDetailVO>) null);
            }
            if (req.getCount() > 1000) {
                return GenericResponse.error("数量(count)不能超过1000", (List<WecomTmCouponDetailVO>) null);
            }
            List<WecomTmCouponDetailVO> result = wecomTmCouponService.issue(req.getCouponId(), req.getCount());
            return GenericResponse.success(result);
        } catch (Exception e) {
            log.error("发放消费券失败", e);
            return GenericResponse.error("发放失败: " + e.getMessage(), (List<WecomTmCouponDetailVO>) null);
        }
    }
}
