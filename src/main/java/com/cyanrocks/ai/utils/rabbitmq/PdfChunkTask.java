package com.cyanrocks.ai.utils.rabbitmq;

import lombok.Data;

import java.io.Serializable;
import java.nio.file.Path;

/**
 * @Author wjq
 * @Date 2026/1/7 13:28
 */
@Data
public class PdfChunkTask implements Serializable {
    private static final long serialVersionUID = 1L;

    private String requestId;
    private String requestStr;
    /**
     * 分片文件在 OSS 上的路径。
     *
     * 新消息只传路径、不传文件字节：分片动辄几十 MB，直接序列化进消息会撑爆 broker 内存，
     * 写超大 frame 时容易触发 Connection reset / Broken pipe，最终表现成上传接口 500。
     */
    private String chunkSource;
    /**
     * 历史消息里内嵌的分片字节，仅为兼容队列中未消费完的旧消息，新消息不再使用。
     */
    private byte[] splitPdf;
    private int batchNo;
    private String source;
    private String originalFilename;
}
