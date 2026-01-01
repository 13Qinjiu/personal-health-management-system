package com.example.web.service;

import java.io.IOException;
import java.util.Map;

import com.example.web.dto.PaymentDto;
import com.example.web.dto.query.PaymentPagedInput;
import com.example.web.tools.dto.IdInput;
import com.example.web.tools.dto.PagedResult;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface PaymentService {
    String CreateOrder(PaymentDto input);
    Map<String, Object> Alipay(PaymentDto input);
    Map<String, Object> WeChatPay(PaymentDto input);
    String AlipayNotify(HttpServletRequest request);
    String WeChatNotify(HttpServletRequest request);
    String AlipayReturn(HttpServletRequest request);
    boolean MockPay(PaymentDto input);
    PagedResult<PaymentDto> List(PaymentPagedInput input);
    void Export(String query, HttpServletResponse response) throws IOException;
    void Delete(IdInput input);
    boolean HasPurchasedAiAnalysis(Integer userId);
    void PaymentPage(String orderId, HttpServletResponse response) throws IOException;
    Map<String, Object> QueryPaymentStatus(String orderId);
}
