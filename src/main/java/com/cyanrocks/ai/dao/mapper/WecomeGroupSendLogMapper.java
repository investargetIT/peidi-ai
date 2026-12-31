package com.cyanrocks.ai.dao.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cyanrocks.ai.dao.entity.WecomeGroupSendLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 企微群发执行日志Mapper
 * @author yangshihao
 */
@Mapper
@DS("slave")
public interface WecomeGroupSendLogMapper extends BaseMapper<WecomeGroupSendLog> {
}
