package com.example.web.tools;

import com.alipay.easysdk.factory.Factory;
import com.alipay.easysdk.kernel.Config;
import com.alipay.easysdk.payment.common.models.AlipayTradeCloseResponse;
import com.alipay.easysdk.payment.common.models.AlipayTradeQueryResponse;
import com.alipay.easysdk.payment.page.models.AlipayTradePagePayResponse;
import com.alipay.easysdk.payment.wap.models.AlipayTradeWapPayResponse;
import com.example.web.config.AlipayConfig;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class AlipayUtil {

    @Resource
    private AlipayConfig alipayConfig;

    @PostConstruct
    public void init() {
        Config config = new Config();
        config.protocol = "https";
        config.gatewayHost = "openapi-sandbox.dl.alipaydev.com";
        config.appId = alipayConfig.getAppId();
        config.signType = alipayConfig.getSignType();
        config.alipayPublicKey = alipayConfig.getPublicKey();
        config.merchantPrivateKey = alipayConfig.getPrivateKey();
        config.notifyUrl = alipayConfig.getNotifyUrl();

        Factory.setOptions(config);
    }

    public Map<String, Object> createMiniProgramPay(String orderId, Integer totalFee, String description, Integer userId) {
        Map<String, Object> result = new HashMap<>();

        try {
            AlipayTradeQueryResponse response = Factory.Payment.Common()
                    .query(orderId);

            if ("TRADE_SUCCESS".equals(response.code) || "TRADE_FINISHED".equals(response.code)) {
                result.put("success", true);
                result.put("tradeNo", response.tradeNo);
                result.put("outTradeNo", response.outTradeNo);
                result.put("tradeStatus", response.tradeStatus);
            } else {
                result.put("success", false);
                result.put("errorMsg", "订单未支付或不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("errorMsg", e.getMessage());
        }

        return result;
    }

    public Map<String, Object> createSandboxPayOrder(String orderId, Integer totalFee, String description, Integer userId) {
        Map<String, Object> result = new HashMap<>();

        try {
            String returnUrl = "http://localhost:7245/Payment/AlipayReturn";
            AlipayTradeWapPayResponse response = Factory.Payment.Wap()
                    .pay(description, orderId, String.valueOf(totalFee / 100.0), "", returnUrl);

            result.put("success", true);
            result.put("form", response.body);
            result.put("tradeNo", "sandbox_trade_no_" + orderId);
            result.put("outTradeNo", orderId);
            result.put("sandbox", true);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("errorMsg", e.getMessage());
        }

        return result;
    }

    public Map<String, Object> createH5Pay(String orderId, Integer totalFee, String description, String returnUrl) {
        Map<String, Object> result = new HashMap<>();

        try {
            AlipayTradeWapPayResponse response = Factory.Payment.Wap()
                    .pay(description, orderId, String.valueOf(totalFee / 100.0), "", returnUrl);

            result.put("success", true);
            result.put("form", response.body);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("errorMsg", e.getMessage());
        }

        return result;
    }

    public Map<String, Object> createPagePay(String orderId, Integer totalFee, String description, String returnUrl) {
        Map<String, Object> result = new HashMap<>();

        try {
            AlipayTradePagePayResponse response = Factory.Payment.Page()
                    .pay(description, orderId, String.valueOf(totalFee / 100.0), returnUrl);

            result.put("success", true);
            result.put("form", response.body);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("errorMsg", e.getMessage());
        }

        return result;
    }

    public boolean verifyNotify(Map<String, String> params) {
        try {
            return Factory.Payment.Common().verifyNotify(params);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public String buildNotifyResponse(boolean success) {
        if (success) {
            return "success";
        } else {
            return "fail";
        }
    }

    public Map<String, Object> queryOrder(String orderId) {
        Map<String, Object> result = new HashMap<>();

        try {
            AlipayTradeQueryResponse response = Factory.Payment.Common()
                    .query(orderId);

            if ("10000".equals(response.code)) {
                result.put("success", true);
                result.put("tradeStatus", response.tradeStatus);
                result.put("tradeNo", response.tradeNo);
                result.put("outTradeNo", response.outTradeNo);
            } else {
                result.put("success", false);
                result.put("errorMsg", response.subMsg);
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("errorMsg", e.getMessage());
        }

        return result;
    }

    public Map<String, Object> closeOrder(String orderId) {
        Map<String, Object> result = new HashMap<>();

        try {
            AlipayTradeCloseResponse response = Factory.Payment.Common()
                    .close(orderId);

            if ("10000".equals(response.code)) {
                result.put("success", true);
            } else {
                result.put("success", false);
                result.put("errorMsg", response.subMsg);
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("errorMsg", e.getMessage());
        }

        return result;
    }
}
