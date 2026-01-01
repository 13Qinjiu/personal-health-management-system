package com.example.web.tools;

import com.example.web.config.SmsConfig;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.security.MessageDigest;
import java.util.HashMap;
import java.util.Map;

@Component
public class SmsUtil {

    private static SmsConfig smsConfig;

    @Resource
    public void setSmsConfig(SmsConfig smsConfig) {
        SmsUtil.smsConfig = smsConfig;
    }

    private static String md5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] bytes = md.digest(input.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    public static boolean sendSms(String phoneNumber, String code) {
        if (smsConfig.getMockMode()) {
            System.out.println("【模拟短信发送】手机号: " + phoneNumber + " 验证码: " + code);
            return true;
        }

        try {
            String content = "【健康管理系统】您的验证码是" + code + "，5分钟内有效。";
            String md5Password = md5(smsConfig.getPassword());
            String url = String.format("%s?u=%s&p=%s&m=%s&c=%s",
                    smsConfig.getApiUrl(),
                    smsConfig.getUsername(),
                    md5Password,
                    phoneNumber,
                    java.net.URLEncoder.encode(content, "UTF-8"));

            System.out.println("【短信发送】URL: " + url);

            String response = HttpUtils.Get(url, null);
            System.out.println("【短信发送】响应: " + response);
            
            return response != null && response.startsWith("0");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("【短信发送】异常: " + e.getMessage());
            return false;
        }
    }
}
