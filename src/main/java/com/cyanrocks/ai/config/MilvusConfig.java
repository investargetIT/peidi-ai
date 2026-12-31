package com.cyanrocks.ai.config;

import io.milvus.v2.client.ConnectConfig;
import io.milvus.v2.client.MilvusClientV2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

/**
 * Milvus 客户端单例配置。
 * MilvusClientV2 底层基于 gRPC/Netty 通道，线程安全，应全局复用避免频繁创建导致堆外内存与线程泄漏。
 * 使用 @Lazy（需配合注入点 @Lazy）延迟到首次实际调用时再建立连接，避免 Milvus 暂不可达时阻塞应用启动。
 */
@Configuration
public class MilvusConfig {

    @Value("${milvus.uri}")
    private String milvusUri;

    @Bean(destroyMethod = "close")
    @Lazy
    public MilvusClientV2 milvusClientV2() {
        ConnectConfig config = ConnectConfig.builder()
                .uri(milvusUri)
                .build();
        return new MilvusClientV2(config);
    }
}
