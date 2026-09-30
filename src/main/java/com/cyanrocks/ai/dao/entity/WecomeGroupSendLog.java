package com.cyanrocks.ai.dao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 企微群发执行日志实体类
 * 记录每次群发策略执行的推送明细（哪些人被推送等）
 * @author yangshihao
 */
@Entity
@Table(name = "wecom_group_send_log")
@Data
@TableName("wecom_group_send_log")
public class WecomeGroupSendLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY, generator = "JDBC")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 群发策略配置ID
     */
    @Column(name = "config_id", nullable = false)
    @TableField("config_id")
    private Long configId;

    /**
     * 发送者企微成员ID
     */
    @Column(name = "sender", length = 100)
    @TableField("sender")
    private String sender;

    /**
     * 客户入群N天后触发群发
     */
    @Column(name = "days_ago")
    @TableField("days_ago")
    private Integer daysAgo;

    /**
     * 目标客户加入日期（daysAgo天前当天）
     */
    @Column(name = "target_date")
    @TableField("target_date")
    private LocalDate targetDate;

    /**
     * 标签过滤条件
     */
    @Column(name = "tag_filter", length = 100)
    @TableField("tag_filter")
    private String tagFilter;

    /**
     * 过滤前查询到的目标客户数
     */
    @Column(name = "target_count")
    @TableField("target_count")
    private Integer targetCount;

    /**
     * 实际推送客户数
     */
    @Column(name = "send_count")
    @TableField("send_count")
    private Integer sendCount;

    /**
     * 推送失败的客户数
     */
    @Column(name = "fail_count")
    @TableField("fail_count")
    private Integer failCount;

    /**
     * 推送客户明细,JSON数组
     * 元素包含 external_userid/tags 等信息
     */
    @Column(name = "push_detail", columnDefinition = "TEXT")
    @TableField("push_detail")
    private String pushDetail;

    /**
     * 推送失败的客户ID列表,JSON数组
     */
    @Column(name = "fail_list", columnDefinition = "TEXT")
    @TableField("fail_list")
    private String failList;

    /**
     * 企微群发任务msgid
     */
    @Column(name = "msgid", length = 128)
    @TableField("msgid")
    private String msgid;

    /**
     * 执行状态：1-成功，0-失败，2-跳过（无目标客户）
     */
    @Column(name = "status", nullable = false)
    @TableField("status")
    private Integer status;

    /**
     * 失败原因
     */
    @Column(name = "error_msg", length = 1000)
    @TableField("error_msg")
    private String errorMsg;

    /**
     * 创建时间
     */
    @Column(name = "created_at", nullable = false)
    @TableField("created_at")
    private LocalDateTime createdAt;
}
