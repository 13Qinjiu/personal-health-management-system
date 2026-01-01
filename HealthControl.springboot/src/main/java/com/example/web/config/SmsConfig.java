package com.example.web.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "sms")
public class SmsConfig {

    private String username;

    private String password;

    private String apiUrl = "http://api.smsbao.com/sms";

    private Boolean mockMode = true;
}
