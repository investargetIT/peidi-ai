package com.cyanrocks.ai.dao.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cyanrocks.ai.dao.entity.WecomTmCoupon;
import com.cyanrocks.ai.vo.WecomTmCouponStockVO;
import com.cyanrocks.ai.vo.WecomTmCouponUsageVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 企业微信天猫消费券Mapper
 * @author yangshihao
 */
@Mapper
@DS("slave")
public interface WecomTmCouponMapper extends BaseMapper<WecomTmCoupon> {

    /**
     * 按券ID分组查询使用方法（当前时间必须在券的起止时间内）
     * @return 券ID及使用方法列表
     */
    @Select("SELECT coupon_id AS couponId, coupon_usage AS couponUsage FROM wecom_tm_coupon "
            + "WHERE is_del = 0 AND NOW() BETWEEN start_time AND end_time GROUP BY coupon_id")
    List<WecomTmCouponUsageVO> selectUsageList();

    /**
     * 按券ID分组统计剩余未发放数量
     * @return 券ID及剩余库存列表
     */
    @Select("SELECT coupon_id AS couponId, count(*) AS count FROM wecom_tm_coupon "
            + "WHERE is_issued = 0 AND is_del = 0 GROUP BY coupon_id")
    List<WecomTmCouponStockVO> selectStockList();
}
