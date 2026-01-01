package com.example.web.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "wechat.pay")
public class WeChatPayConfig {

    private String mchId;
    private String apiKey;
    private String certSerialNo;
    private String certPath;
    private String certPassword;
    private String apiV3Key;
    private String appId;
    private String appSecret;
    private String notifyUrl;
    private Boolean sandbox;
    private String sandboxMchId;
    private String sandboxApiKey;

    public String getMchId() {
        return sandbox ? sandboxMchId : mchId;
    }

    public String getApiKey() {
        return sandbox ? sandboxApiKey : apiKey;
    }
}
