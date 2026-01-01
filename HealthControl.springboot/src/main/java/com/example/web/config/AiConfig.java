package com.example.web.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * AI配置
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "ai")
public class AiConfig {

    /**
     * DeepSeek API Key
     */
    private String apiKey;

    /**
     * API URL
     */
    private String apiUrl;  //聊天补全

    /**
     * 模型名称
     */
    private String model;

    /**
     * 最大token数
     */
    private Integer maxTokens;

    /**
     * 温度参数
     */
    private Double temperature;

    /**
     * 是否启用模拟模式（用于测试）
     * true: 从本地airesult.txt文件读取模拟数据
     * false: 调用真实的DeepSeek API
     */
    private Boolean mockMode;
}
