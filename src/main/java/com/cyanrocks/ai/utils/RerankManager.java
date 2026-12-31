package com.cyanrocks.ai.utils;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.dashscope.exception.ApiException;
import com.alibaba.dashscope.exception.InputRequiredException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import com.alibaba.dashscope.rerank.TextReRank;
import com.alibaba.dashscope.rerank.TextReRankOutput;
import com.alibaba.dashscope.rerank.TextReRankParam;
import com.alibaba.dashscope.rerank.TextReRankResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * DashScope 重排(rerank)封装
 * 基于 gte-rerank-v2 交叉编码器，对"问题-候选文档"对输出相关度分数(0~1)，
 * 解决纯向量检索分数无区分度的问题。
 * @Author yangshihao
 * @Date 2026/9/4
 */
@Slf4j
@Component
public class RerankManager {

    @Value("${dashscope.api-key}")
    private String dashscopeApiKey;

    @Value("${dashscope.rerank.model:gte-rerank-v2}")
    private String rerankModel;

    /**
     * 对候选文档按 query 重排(失败自动重试一次)
     * @param query 查询问题
     * @param documents 候选文档列表
     * @return 与 documents 下标一一对应的相关度分数(0~1)，任一文档未返回分数时对应位置为 0.0
     */
    public List<Double> rerank(String query, List<String> documents) {
        RuntimeException last = null;
        for (int attempt = 1; attempt <= 2; attempt++) {
            try {
                List<Double> scores = doRerank(query, documents);
                if (attempt > 1) {
                    log.info("Rerank 重试成功, query={}", query);
                }
                return scores;
            } catch (ApiException | NoApiKeyException | InputRequiredException e) {
                last = new RuntimeException("Rerank failed: " + e.getMessage(), e);
                log.warn("Rerank 第{}次调用失败(将{}), query={}, err={}",
                        attempt, attempt < 2 ? "重试" : "抛出降级", query, e.getMessage());
            }
        }
        throw last;
    }

    private List<Double> doRerank(String query, List<String> documents)
            throws ApiException, NoApiKeyException, InputRequiredException {
        TextReRankParam param = TextReRankParam.builder()
                .model(rerankModel)
                .apiKey(dashscopeApiKey)
                .query(query)
                .documents(documents)
                .returnDocuments(false)
                .build();
        TextReRank client = new TextReRank();
        TextReRankResult result = client.call(param);
        if (null == result || null == result.getOutput()
                || CollectionUtil.isEmpty(result.getOutput().getResults())) {
            throw new RuntimeException("Rerank output is empty");
        }
        List<Double> scores = new ArrayList<>(Collections.nCopies(documents.size(), 0.0));
        for (TextReRankOutput.Result item : result.getOutput().getResults()) {
            if (null != item.getIndex() && item.getIndex() >= 0 && item.getIndex() < documents.size()
                    && null != item.getRelevanceScore()) {
                scores.set(item.getIndex(), item.getRelevanceScore());
            }
        }
        return scores;
    }
}
