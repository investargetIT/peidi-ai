package com.cyanrocks.ai.service;

import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.cyanrocks.ai.dao.entity.WecomTmCoupon;
import com.cyanrocks.ai.dao.mapper.WecomTmCouponMapper;
import com.cyanrocks.ai.vo.WecomTmCouponDetailVO;
import com.cyanrocks.ai.vo.WecomTmCouponStockVO;
import com.cyanrocks.ai.vo.WecomTmCouponUsageVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 企业微信天猫消费券服务类
 * @author yangshihao
 */
@Slf4j
@Service
public class WecomTmCouponService {

    @Autowired
    private WecomTmCouponMapper wecomTmCouponMapper;

    @Autowired
    private TransactionTemplate transactionTemplate;

    /**
     * 新增消费券
     * @param coupon 消费券实体
     * @return 新增后的消费券（含ID）
     */
    public WecomTmCoupon insert(WecomTmCoupon coupon) {
        try {
            LocalDateTime now = LocalDateTime.now();
            if (coupon.getCreatedAt() == null) {
                coupon.setCreatedAt(now);
            }
            if (coupon.getUpdatedAt() == null) {
                coupon.setUpdatedAt(now);
            }
            if (coupon.getIsDel() == null) {
                coupon.setIsDel(0);
            }
            if (coupon.getSortOrder() == null) {
                coupon.setSortOrder(0);
            }
            if (coupon.getIsIssued() == null) {
                coupon.setIsIssued(0);
            }
            wecomTmCouponMapper.insert(coupon);
            log.info("新增天猫消费券成功，id={}, couponId={}", coupon.getId(), coupon.getCouponId());
            return coupon;
        } catch (Exception e) {
            log.error("新增天猫消费券失败, couponId={}", coupon.getCouponId(), e);
            return null;
        }
    }

    /**
     * 查询券ID及使用方法（按券ID分组）
     * @return 券ID及使用方法列表
     */
    public List<WecomTmCouponUsageVO> listUsage() {
        try {
            List<WecomTmCouponUsageVO> list = wecomTmCouponMapper.selectUsageList();
            log.info("查询券使用方法成功，条数={}", list == null ? 0 : list.size());
            return list;
        } catch (Exception e) {
            log.error("查询券使用方法失败", e);
            return java.util.Collections.emptyList();
        }
    }

    /**
     * 按券ID分组统计剩余未发放数量
     * @return 券ID及剩余库存列表
     */
    public List<WecomTmCouponStockVO> listStock() {
        try {
            List<WecomTmCouponStockVO> list = wecomTmCouponMapper.selectStockList();
            log.info("查询券剩余库存成功，条数={}", list == null ? 0 : list.size());
            return list;
        } catch (Exception e) {
            log.error("查询券剩余库存失败", e);
            return java.util.Collections.emptyList();
        }
    }

    /**
     * 发放消费券：锁定该券ID下未发放(is_issued=0)的数据，并置为已发放(is_issued=1)
     * @param couponId 券ID（业务编号）
     * @param count    发放数量
     * @return 成功发放的消费券列表（不足时返回实际数量），只返回推广方式、使用方法、起止时间、推广链接
     */
    public List<WecomTmCouponDetailVO> issue(String couponId, int count) {
        // 事务开启前先切换到 slave 数据源，否则 TransactionTemplate 会绑定到 primary(master)，
        // 导致事务内 @DS("slave") 失效、FOR UPDATE 查询走错库
        DynamicDataSourceContextHolder.push("slave");
        try {
            List<WecomTmCoupon> list = doIssue(couponId, count);
            return list.stream().map(this::toDetailVO).collect(Collectors.toList());
        } finally {
            DynamicDataSourceContextHolder.poll();
        }
    }

    private List<WecomTmCoupon> doIssue(String couponId, int count) {
        return transactionTemplate.execute(status -> {
            // 1. 查询未发放的数据并加行锁，防止并发重复发放
            QueryWrapper<WecomTmCoupon> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("coupon_id", couponId)
                    .eq("is_issued", 0)
                    .orderByAsc("id")
                    .last("LIMIT " + count + " FOR UPDATE");
            List<WecomTmCoupon> list = wecomTmCouponMapper.selectList(queryWrapper);
            if (list == null || list.isEmpty()) {
                log.info("发放消费券无可用数据，couponId={}", couponId);
                return Collections.<WecomTmCoupon>emptyList();
            }

            // 2. 将这些数据置为已发放，使用时间记为当前时间（再校验一次 is_issued=0，兜底并发）
            List<Long> ids = list.stream().map(WecomTmCoupon::getId).collect(Collectors.toList());
            LocalDateTime now = LocalDateTime.now();
            WecomTmCoupon update = new WecomTmCoupon();
            update.setIsIssued(1);
            update.setUseTime(now);
            update.setUpdatedAt(now);
            UpdateWrapper<WecomTmCoupon> updateWrapper = new UpdateWrapper<>();
            updateWrapper.in("id", ids).eq("is_issued", 0);
            int updated = wecomTmCouponMapper.update(update, updateWrapper);
            log.info("发放消费券，couponId={}, 请求={}, 实际发放={}", couponId, count, updated);

            // 3. 返回发放数据（内存中标记为已发放）
            list.forEach(c -> c.setIsIssued(1));
            return list;
        });
    }

    /**
     * 实体转详情VO（只保留推广方式、使用方法、起止时间、推广链接）
     */
    private WecomTmCouponDetailVO toDetailVO(WecomTmCoupon coupon) {
        WecomTmCouponDetailVO vo = new WecomTmCouponDetailVO();
        vo.setPromotionType(coupon.getPromotionType());
        vo.setCouponUsage(coupon.getCouponUsage());
        vo.setStartTime(coupon.getStartTime());
        vo.setEndTime(coupon.getEndTime());
        vo.setPromotionLink(coupon.getPromotionLink());
        return vo;
    }
}
