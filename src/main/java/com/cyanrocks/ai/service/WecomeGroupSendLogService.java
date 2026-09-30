package com.cyanrocks.ai.service;

import com.cyanrocks.ai.dao.entity.WecomeGroupSendLog;
import com.cyanrocks.ai.dao.mapper.WecomeGroupSendLogMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 企微群发执行日志服务类
 * 记录每次群发策略执行的推送明细
 * @author yangshihao
 */
@Slf4j
@Service
public class WecomeGroupSendLogService {

    @Autowired
    private WecomeGroupSendLogMapper wecomGroupSendLogMapper;

    /**
     * 记录群发执行日志
     * 日志记录失败不影响群发主流程
     * @param sendLog 日志实体
     */
    public void record(WecomeGroupSendLog sendLog) {
        try {
            if (sendLog.getCreatedAt() == null) {
                sendLog.setCreatedAt(LocalDateTime.now());
            }
            wecomGroupSendLogMapper.insert(sendLog);
        } catch (Exception e) {
            log.error("记录群发执行日志失败, configId={}", sendLog.getConfigId(), e);
        }
    }
}
