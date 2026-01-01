package com.example.web.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "alipay")
public class AlipayConfig {

    private String appId;

    private String privateKey;

    private String publicKey;

    private String serverUrl;

    private String notifyUrl;

    private String returnUrl;

    private String charset;

    private String signType;

    private String format;

    private Boolean sandbox;

    private String sandboxAppId;

    private String sandboxPrivateKey;

    private String sandboxPublicKey;

    public String getAppId() {
        return sandbox ? sandboxAppId : appId;
    }

    public String getPrivateKey() {
        return removePemHeaders(sandbox ? sandboxPrivateKey : privateKey);
    }

    public String getPublicKey() {
        return removePemHeaders(sandbox ? sandboxPublicKey : publicKey);
    }

    private String removePemHeaders(String key) {
        if (key == null) {
            return null;
        }
        return key.replaceAll("-----BEGIN PRIVATE KEY-----", "")
                   .replaceAll("-----END PRIVATE KEY-----", "")
                   .replaceAll("-----BEGIN PUBLIC KEY-----", "")
                   .replaceAll("-----END PUBLIC KEY-----", "")
                   .replaceAll("\\s", "");
    }
}
