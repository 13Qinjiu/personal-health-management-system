package com.example.web.tools;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.example.web.config.WeChatPayConfig;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

@Component
public class WeChatPayUtil {

    @Resource
    private WeChatPayConfig weChatPayConfig;

    public String generateNonceStr() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 32);
    }

    public String generateSign(Map<String, Object> params) {
        List<String> keys = new ArrayList<>(params.keySet());
        Collections.sort(keys);

        StringBuilder sb = new StringBuilder();
        for (String key : keys) {
            if (params.get(key) != null && !"".equals(params.get(key)) && !"sign".equals(key)) {
                sb.append(key).append("=").append(params.get(key)).append("&");
            }
        }
        sb.append("key=").append(weChatPayConfig.getApiKey());

        return md5(sb.toString()).toUpperCase();
    }

    public String generateHmacSHA256Sign(String data) {
        try {
            Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
            SecretKeySpec secret_key = new SecretKeySpec(weChatPayConfig.getApiV3Key().getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            sha256_HMAC.init(secret_key);
            byte[] array = sha256_HMAC.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte item : array) {
                sb.append(Integer.toHexString((item & 0xFF) | 0x100).substring(1, 3));
            }
            return sb.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private String md5(String data) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] array = md.digest(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte item : array) {
                sb.append(Integer.toHexString((item & 0xFF) | 0x100).substring(1, 3));
            }
            return sb.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public String createMiniProgramPayOrder(String orderId, String openid, Integer totalFee, String body) {
        Map<String, Object> params = new HashMap<>();
        params.put("appid", weChatPayConfig.getAppId());
        params.put("mch_id", weChatPayConfig.getMchId());
        params.put("nonce_str", generateNonceStr());
        params.put("body", body);
        params.put("out_trade_no", orderId);
        params.put("total_fee", totalFee);
        params.put("spbill_create_ip", "127.0.0.1");
        params.put("notify_url", weChatPayConfig.getNotifyUrl());
        params.put("trade_type", "JSAPI");
        params.put("openid", openid);

        String sign = generateSign(params);
        params.put("sign", sign);

        String xml = mapToXml(params);

        return xml;
    }

    public Map<String, Object> createMiniProgramPayParams(String prepayId) {
        Map<String, Object> params = new HashMap<>();
        String timeStamp = String.valueOf(System.currentTimeMillis() / 1000);
        String nonceStr = generateNonceStr();
        String packageStr = "prepay_id=" + prepayId;

        Map<String, Object> signParams = new HashMap<>();
        signParams.put("appId", weChatPayConfig.getAppId());
        signParams.put("timeStamp", timeStamp);
        signParams.put("nonceStr", nonceStr);
        signParams.put("package", packageStr);
        signParams.put("signType", "MD5");

        String sign = generateSign(signParams);

        params.put("appId", weChatPayConfig.getAppId());
        params.put("timeStamp", timeStamp);
        params.put("nonceStr", nonceStr);
        params.put("package", packageStr);
        params.put("signType", "MD5");
        params.put("paySign", sign);

        return params;
    }

    public Map<String, Object> createMiniProgramPay(String orderId, Integer totalFee, String description, Integer userId) {
        Map<String, Object> sandboxOrder = createSandboxPayOrder(orderId, "sandbox_openid_" + userId, totalFee, description);
        String prepayId = (String) sandboxOrder.get("prepay_id");
        return createMiniProgramPayParams(prepayId);
    }

    public Map<String, Object> createSandboxPayOrder(String orderId, String openid, Integer totalFee, String body) {
        Map<String, Object> result = new HashMap<>();
        result.put("prepay_id", "sandbox_prepay_id_" + orderId);
        result.put("code_url", "weixin://wxpay/bizpayurl?pr=" + orderId);
        return result;
    }

    private String mapToXml(Map<String, Object> params) {
        StringBuilder sb = new StringBuilder();
        sb.append("<xml>");
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            sb.append("<").append(entry.getKey()).append(">")
                    .append(entry.getValue())
                    .append("</").append(entry.getKey()).append(">");
        }
        sb.append("</xml>");
        return sb.toString();
    }

    public Map<String, Object> xmlToMap(String xml) {
        Map<String, Object> map = new HashMap<>();
        try {
            String[] elements = xml.split("<");
            for (String element : elements) {
                if (element.length() > 0 && element.contains(">")) {
                    String key = element.substring(0, element.indexOf(">"));
                    String value = element.substring(element.indexOf(">") + 1);
                    if (value.contains("</")) {
                        value = value.substring(0, value.indexOf("</"));
                    }
                    if (!key.isEmpty() && !key.equals("xml") && !key.equals("?xml")) {
                        map.put(key, value);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return map;
    }

    public boolean verifyNotify(String xml) {
        Map<String, Object> map = xmlToMap(xml);
        String sign = (String) map.get("sign");
        if (sign == null || sign.isEmpty()) {
            return false;
        }
        map.remove("sign");
        String calculatedSign = generateSign(map);
        return sign.equals(calculatedSign);
    }

    public Map<String, Object> parseNotify(String xml) {
        return xmlToMap(xml);
    }

    public String buildNotifyResponse(String returnCode, String returnMsg) {
        Map<String, Object> response = new HashMap<>();
        response.put("return_code", returnCode);
        response.put("return_msg", returnMsg);
        return mapToXml(response);
    }
}
