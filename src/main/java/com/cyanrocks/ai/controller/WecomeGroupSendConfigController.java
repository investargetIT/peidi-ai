package com.cyanrocks.ai.controller;

import com.cyanrocks.ai.dao.entity.WecomeGroupSendConfig;
import com.cyanrocks.ai.service.WecomeGroupSendConfigService;
import com.cyanrocks.ai.utils.OssUtils;
import com.cyanrocks.ai.vo.response.GenericResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 企微群发策略配置控制器
 * 提供群发策略的增删改查接口，实现策略动态管理
 * @author yangshihao
 */
@Slf4j
@RestController
@RequestMapping("/ai/wecom/group-send")
@Api(tags = {"企微群发策略配置接口"})
@CrossOrigin(origins = "*")
public class WecomeGroupSendConfigController {

    @Autowired
    private WecomeGroupSendConfigService wecomeGroupSendConfigService;

    @Autowired
    private OssUtils ossUtils;

    // ==================== 图片上传接口 ====================

    /**
     * 上传群发图片
     * 上传图片到OSS，返回图片URL，前端拿到URL后通过 /add 或 /update 接口的 imageUrl 字段存储到策略配置
     */
    @PostMapping("/upload/image")
    @ApiOperation(value = "上传群发图片")
    public GenericResponse<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file) {
        try {
            if (file == null || file.isEmpty()) {
                return GenericResponse.error("上传文件不能为空", (Map<String, String>) null);
            }

            // 生成OSS对象名
            String originalFilename = file.getOriginalFilename();
            String objectName = "wecom/group-send/" + System.currentTimeMillis() + "_" + originalFilename;

            // 上传到OSS
            ossUtils.uploadToOss(objectName, file.getBytes());

            // 获取访问URL
            String imageUrl = ossUtils.downloadUrl(objectName);

            Map<String, String> result = new HashMap<>();
            result.put("objectName", objectName);
            result.put("imageUrl", imageUrl);

            return GenericResponse.success(result);
        } catch (IOException e) {
            log.error("读取上传文件失败", e);
            return GenericResponse.error("读取文件失败: " + e.getMessage(), (Map<String, String>) null);
        } catch (Exception e) {
            log.error("上传图片失败", e);
            return GenericResponse.error("上传失败: " + e.getMessage(), (Map<String, String>) null);
        }
    }

    // ==================== 查询接口 ====================

    /**
     * 查询所有有效策略（未删除的）
     */
    @GetMapping("/list")
    @ApiOperation(value = "查询所有有效策略")
    public GenericResponse<List<WecomeGroupSendConfig>> list() {
        try {
            List<WecomeGroupSendConfig> configs = wecomeGroupSendConfigService.listValid();
            return GenericResponse.success(configs);
        } catch (Exception e) {
            log.error("查询群发策略列表失败", e);
            return GenericResponse.error("查询失败: " + e.getMessage(), (List<WecomeGroupSendConfig>) null);
        }
    }

    // ==================== 新增接口 ====================

    /**
     * 新增群发策略
     */
    @PostMapping("/add")
    @ApiOperation(value = "新增群发策略")
    public GenericResponse<WecomeGroupSendConfig> add(@RequestBody WecomeGroupSendConfig config) {
        try {
            // 参数校验
            if (StringUtils.isBlank(config.getSender())) {
                return GenericResponse.error("发送者(sender)不能为空", (WecomeGroupSendConfig) null);
            }
            if (StringUtils.isBlank(config.getContent())) {
                return GenericResponse.error("群发文案(content)不能为空", (WecomeGroupSendConfig) null);
            }
            // 核心字段校验
            if (config.getDaysAgo() == null || config.getDaysAgo() < 0) {
                return GenericResponse.error("核心字段daysAgo必须为非负整数", (WecomeGroupSendConfig) null);
            }
            if (config.getTagFilter() != null && config.getTagFilter().length() > 100) {
                return GenericResponse.error("标签过滤(tagFilter)长度不能超过100", (WecomeGroupSendConfig) null);
            }

            WecomeGroupSendConfig result = wecomeGroupSendConfigService.insert(config);
            if (result != null) {
                return GenericResponse.success(result);
            }
            return GenericResponse.error("新增失败", (WecomeGroupSendConfig) null);
        } catch (Exception e) {
            log.error("新增群发策略失败", e);
            return GenericResponse.error("新增失败: " + e.getMessage(), (WecomeGroupSendConfig) null);
        }
    }

    // ==================== 修改接口 ====================

    /**
     * 更新群发策略
     * 支持动态修改daysAgo等核心参数，修改后下次定时任务执行时生效
     */
    @PostMapping("/update")
    @ApiOperation(value = "更新群发策略")
    public GenericResponse<WecomeGroupSendConfig> update(@RequestBody WecomeGroupSendConfig config) {
        try {
            // 参数校验
            if (config.getId() == null) {
                return GenericResponse.error("策略ID不能为空", (WecomeGroupSendConfig) null);
            }

            // 检查是否存在
            WecomeGroupSendConfig existing = wecomeGroupSendConfigService.getById(config.getId());
            if (existing == null) {
                return GenericResponse.error("策略不存在", (WecomeGroupSendConfig) null);
            }

            // 校验核心字段daysAgo
            if (config.getDaysAgo() != null && config.getDaysAgo() < 0) {
                return GenericResponse.error("核心字段daysAgo必须为非负整数", (WecomeGroupSendConfig) null);
            }
            if (config.getTagFilter() != null && config.getTagFilter().length() > 100) {
                return GenericResponse.error("标签过滤(tagFilter)长度不能超过100", (WecomeGroupSendConfig) null);
            }

            WecomeGroupSendConfig result = wecomeGroupSendConfigService.update(config);
            if (result != null) {
                return GenericResponse.success(result);
            }
            return GenericResponse.error("更新失败", (WecomeGroupSendConfig) null);
        } catch (Exception e) {
            log.error("更新群发策略失败", e);
            return GenericResponse.error("更新失败: " + e.getMessage(), (WecomeGroupSendConfig) null);
        }
    }

    // ==================== 删除接口 ====================

    /**
     * 删除群发策略（逻辑删除）
     * 更新is_del=1，不物理删除数据
     */
    @PostMapping("/delete/{id}")
    @ApiOperation(value = "删除群发策略（逻辑删除）")
    public GenericResponse<Boolean> delete(@PathVariable Long id) {
        try {
            boolean success = wecomeGroupSendConfigService.deleteById(id);
            if (success) {
                return GenericResponse.success(true);
            }
            return GenericResponse.error("删除失败，策略不存在", false);
        } catch (Exception e) {
            log.error("删除群发策略失败，id={}", id, e);
            return GenericResponse.error("删除失败: " + e.getMessage(), false);
        }
    }
}
