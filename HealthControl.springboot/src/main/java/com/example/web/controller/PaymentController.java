package com.example.web.controller;

import java.io.IOException;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.web.dto.PaymentDto;
import com.example.web.dto.query.PaymentPagedInput;
import com.example.web.service.PaymentService;
import com.example.web.tools.dto.IdInput;
import com.example.web.tools.dto.PagedResult;
import com.example.web.tools.dto.ResponseData;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RestController()
@RequestMapping("/Payment")
public class PaymentController {
    @Autowired()
    private PaymentService paymentService;

    @RequestMapping(value = "/favicon.ico", method = RequestMethod.GET)
    public void favicon(HttpServletResponse response) {
        response.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }

    @RequestMapping(value = "/CreateOrder", method = RequestMethod.POST)
    public ResponseData<String> CreateOrder(@RequestBody PaymentDto input) {
        String orderId = paymentService.CreateOrder(input);
        return ResponseData.GetResponseDataInstance(orderId, "订单创建成功", true);
    }

    @RequestMapping(value = "/Alipay", method = RequestMethod.POST)
    public ResponseData<Map<String, Object>> Alipay(@RequestBody PaymentDto input) {
        Map<String, Object> result = paymentService.Alipay(input);
        return ResponseData.GetResponseDataInstance(result, "支付参数生成成功", true);
    }

    @RequestMapping(value = "/WeChatPay", method = RequestMethod.POST)
    public ResponseData<Map<String, Object>> WeChatPay(@RequestBody PaymentDto input) {
        Map<String, Object> result = paymentService.WeChatPay(input);
        return ResponseData.GetResponseDataInstance(result, "支付参数生成成功", true);
    }

    @RequestMapping(value = "/AlipayNotify", method = RequestMethod.POST)
    public String AlipayNotify(HttpServletRequest request) {
        String result = paymentService.AlipayNotify(request);
        return result;
    }

    @RequestMapping(value = "/WeChatNotify", method = RequestMethod.POST)
    public String WeChatNotify(HttpServletRequest request) {
        String result = paymentService.WeChatNotify(request);
        return result;
    }

    @RequestMapping(value = "/AlipayReturn", method = RequestMethod.GET)
    public void AlipayReturn(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String result = paymentService.AlipayReturn(request);
        String outTradeNo = request.getParameter("out_trade_no");
        
        String html = "<!DOCTYPE html>" +
            "<html>" +
            "<head>" +
            "<meta charset='UTF-8'>" +
            "<meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
            "<title>支付结果</title>" +
            "<style>" +
            "body { font-family: Arial, sans-serif; padding: 20px; text-align: center; }" +
            "h1 { color: #28a745; }" +
            ".container { max-width: 600px; margin: 0 auto; }" +
            ".btn { background-color: #007aff; color: white; border: none; padding: 15px 30px; border-radius: 5px; font-size: 16px; cursor: pointer; margin: 10px; }" +
            ".btn:hover { background-color: #0056b3; }" +
            ".info { background-color: #f8f9fa; padding: 15px; border-radius: 5px; margin: 20px 0; }" +
            "</style>" +
            "</head>" +
            "<body>" +
            "<div class='container'>" +
            "<h1>" + result + "</h1>" +
            "<div class='info'>" +
            "<p>订单号：" + (outTradeNo != null ? outTradeNo : "未知") + "</p>" +
            "</div>" +
            "<p>支付成功！正在返回小程序...</p>" +
            "</div>" +
            "<script>" +
            "function closePage() {" +
            "  try {" +
            "    if (typeof wx !== 'undefined' && wx.miniProgram) {" +
            "      wx.miniProgram.navigateBack();" +
            "    } else {" +
            "      window.close();" +
            "    }" +
            "  } catch (e) {" +
            "    console.error('关闭页面失败:', e);" +
            "  }" +
            "}" +
            "setTimeout(closePage, 1500);" +
            "</script>" +
            "</body>" +
            "</html>";
        
        response.setContentType("text/html;charset=UTF-8");
        response.getWriter().write(html);
    }

    @RequestMapping(value = "/MockPay", method = RequestMethod.POST)
    public ResponseData<Boolean> MockPay(@RequestBody PaymentDto input) {
        boolean success = paymentService.MockPay(input);
        if (success) {
            return ResponseData.GetResponseDataInstance(true, "支付成功", true);
        } else {
            return ResponseData.GetResponseDataInstance(false, "支付失败", false);
        }
    }

    @RequestMapping(value = "/List", method = RequestMethod.POST)
    public PagedResult<PaymentDto> List(@RequestBody PaymentPagedInput input) {
        return paymentService.List(input);
    }

    @RequestMapping(value = "/Export", method = RequestMethod.GET)
    public void Export(@RequestParam String query, HttpServletResponse response) throws IOException {
        paymentService.Export(query, response);
    }

    @RequestMapping(value = "/Delete", method = RequestMethod.POST)
    public ResponseData<Boolean> Delete(@RequestBody IdInput input) {
        paymentService.Delete(input);
        return ResponseData.GetResponseDataInstance(true, "删除成功", true);
    }

    @RequestMapping(value = "/HasPurchasedAiAnalysis", method = RequestMethod.POST)
    public ResponseData<Boolean> HasPurchasedAiAnalysis(@RequestBody IdInput input) {
        boolean hasPurchased = paymentService.HasPurchasedAiAnalysis(input.getId());
        return ResponseData.GetResponseDataInstance(hasPurchased, hasPurchased ? "已购买" : "未购买", true);
    }

    @RequestMapping(value = "/PaymentPage", method = RequestMethod.GET)
    public void PaymentPage(@RequestParam String orderId, HttpServletResponse response) throws IOException {
        paymentService.PaymentPage(orderId, response);
    }

    @RequestMapping(value = "/QueryPaymentStatus", method = RequestMethod.POST)
    public ResponseData<Map<String, Object>> QueryPaymentStatus(@RequestBody Map<String, String> input) {
        String orderId = input.get("orderId");
        Map<String, Object> result = paymentService.QueryPaymentStatus(orderId);
        if ((Boolean) result.get("success")) {
            return ResponseData.GetResponseDataInstance(result, (String) result.get("message"), true);
        } else {
            return ResponseData.GetResponseDataInstance(result, (String) result.get("errorMsg"), false);
        }
    }
}
