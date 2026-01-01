package com.example.web.service.impl;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.UUID;

import jakarta.servlet.http.HttpServletRequest;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFRichTextString;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.web.config.AlipayConfig;
import com.example.web.config.WeChatPayConfig;
import com.example.web.dto.PaymentDto;
import com.example.web.dto.query.PaymentPagedInput;
import com.example.web.entity.AppUser;
import com.example.web.entity.Payment;
import com.example.web.mapper.AppUserMapper;
import com.example.web.mapper.PaymentMapper;
import com.example.web.service.PaymentService;
import com.example.web.tools.AlipayUtil;
import com.example.web.tools.Extension;
import com.example.web.tools.WeChatPayUtil;
import com.example.web.tools.dto.IdInput;
import com.example.web.tools.dto.PagedResult;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletResponse;

@Service
public class PaymentServiceImpl implements PaymentService {

    @Autowired
    private PaymentMapper paymentMapper;

    @Autowired
    private AppUserMapper appUserMapper;

    @Autowired
    private AlipayConfig alipayConfig;

    @Autowired
    private AlipayUtil alipayUtil;

    @Autowired
    private WeChatPayConfig weChatPayConfig;

    @Autowired
    private WeChatPayUtil weChatPayUtil;

    @Override
    public String CreateOrder(PaymentDto input) {
        String orderId = generateOrderId();

        Payment payment = new Payment();
        BeanUtils.copyProperties(input, payment);
        payment.setOrderId(orderId);
        payment.setPaymentStatus("PENDING");
        payment.setCreationTime(LocalDateTime.now());

        paymentMapper.insert(payment);

        return orderId;
    }

    @Override
    public boolean MockPay(PaymentDto input) {
        if (input.getIsRealPayment() != null && input.getIsRealPayment()) {
            return false;
        }

        LambdaUpdateWrapper<Payment> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Payment::getOrderId, input.getOrderId())
                .set(Payment::getPaymentStatus, "SUCCESS")
                .set(Payment::getPaymentTime, LocalDateTime.now());

        int updated = paymentMapper.update(null, updateWrapper);

        if (updated > 0) {
            Payment payment = paymentMapper.selectOne(
                    new LambdaQueryWrapper<Payment>().eq(Payment::getOrderId, input.getOrderId()));
            
            if (payment != null && "AI_ANALYSIS".equals(payment.getServiceType())) {
                AppUser user = appUserMapper.selectById(payment.getUserId());
                if (user != null) {
                    user.setHasAiAnalysis(true);
                    appUserMapper.updateById(user);
                }
            }
        }

        return updated > 0;
    }

    @Override
    public PagedResult<PaymentDto> List(PaymentPagedInput input) {
        LambdaQueryWrapper<Payment> queryWrapper = new LambdaQueryWrapper<>();

        if (input.getId() != null && input.getId() != 0) {
            queryWrapper.eq(Payment::getId, input.getId());
        }

        if (Extension.isNotNullOrEmpty(input.getOrderId())) {
            queryWrapper.like(Payment::getOrderId, input.getOrderId());
        }

        if (input.getUserId() != null && input.getUserId() != 0) {
            queryWrapper.eq(Payment::getUserId, input.getUserId());
        }

        if (Extension.isNotNullOrEmpty(input.getServiceType())) {
            queryWrapper.eq(Payment::getServiceType, input.getServiceType());
        }

        if (Extension.isNotNullOrEmpty(input.getPaymentStatus())) {
            queryWrapper.eq(Payment::getPaymentStatus, input.getPaymentStatus());
        }

        if (input.getIsRealPayment() != null) {
            queryWrapper.eq(Payment::getIsRealPayment, input.getIsRealPayment());
        }

        if (input.getCreationTimeStart() != null) {
            queryWrapper.ge(Payment::getCreationTime, input.getCreationTimeStart());
        }

        if (input.getCreationTimeEnd() != null) {
            queryWrapper.le(Payment::getCreationTime, input.getCreationTimeEnd());
        }

        if (input.getPaymentTimeStart() != null) {
            queryWrapper.ge(Payment::getPaymentTime, input.getPaymentTimeStart());
        }

        if (input.getPaymentTimeEnd() != null) {
            queryWrapper.le(Payment::getPaymentTime, input.getPaymentTimeEnd());
        }

        if (input.getAmountMin() != null) {
            queryWrapper.ge(Payment::getAmount, input.getAmountMin());
        }

        if (input.getAmountMax() != null) {
            queryWrapper.le(Payment::getAmount, input.getAmountMax());
        }

        queryWrapper.orderByDesc(Payment::getCreationTime);

        Page<Payment> page = new Page<>(input.getPage(), input.getLimit());
        IPage<Payment> pageRecords = paymentMapper.selectPage(page, queryWrapper);
        Long totalCount = paymentMapper.selectCount(queryWrapper);

        List<PaymentDto> items = Extension.copyBeanList(pageRecords.getRecords(), PaymentDto.class);

        for (PaymentDto item : items) {
            if (item.getUserId() != null) {
                AppUser user = appUserMapper.selectById(item.getUserId());
                if (user != null) {
                    item.setUserName(user.getName());
                }
            }
        }

        return PagedResult.GetInstance(items, totalCount);
    }

    @Override
    public void Export(String query, HttpServletResponse response) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        PaymentPagedInput input = mapper.readValue(query, PaymentPagedInput.class);

        List<PaymentDto> items = List(input).getItems();

        HSSFWorkbook workbook = new HSSFWorkbook();
        HSSFSheet sheet = workbook.createSheet("支付订单表");

        sheet.setDefaultColumnWidth(15);

        HSSFCellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.YELLOW.index);
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        HSSFRow headrow = sheet.createRow(0);

        String[] header = { "订单号", "用户ID", "用户姓名", "服务类型", "支付金额", "支付方式", "支付状态", "是否真实支付", "创建时间", "支付时间" };

        for (int i = 0; i < header.length; i++) {
            HSSFCell cell = headrow.createCell(i);
            HSSFRichTextString text = new HSSFRichTextString(header[i]);
            cell.setCellValue(text);
            cell.setCellStyle(headerStyle);
        }

        for (int i = 0; i < items.size(); i++) {
            PaymentDto payment = items.get(i);

            HSSFRow row = sheet.createRow(i + 1);

            if (payment.getOrderId() != null) {
                row.createCell(0).setCellValue(new HSSFRichTextString(payment.getOrderId()));
            }
            if (payment.getUserId() != null) {
                row.createCell(1).setCellValue(payment.getUserId());
            }
            if (payment.getUserName() != null) {
                row.createCell(2).setCellValue(new HSSFRichTextString(payment.getUserName()));
            }
            if (payment.getServiceType() != null) {
                row.createCell(3).setCellValue(new HSSFRichTextString(payment.getServiceType()));
            }
            if (payment.getAmount() != null) {
                row.createCell(4).setCellValue(payment.getAmount().doubleValue());
            }
            if (payment.getPaymentMethod() != null) {
                row.createCell(5).setCellValue(new HSSFRichTextString(payment.getPaymentMethod()));
            }
            if (payment.getPaymentStatus() != null) {
                row.createCell(6).setCellValue(new HSSFRichTextString(payment.getPaymentStatus()));
            }
            if (payment.getIsRealPayment() != null) {
                row.createCell(7).setCellValue(payment.getIsRealPayment() ? "是" : "否");
            }
            if (payment.getCreationTime() != null) {
                row.createCell(8).setCellValue(new HSSFRichTextString(payment.getCreationTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));
            }
            if (payment.getPaymentTime() != null) {
                row.createCell(9).setCellValue(new HSSFRichTextString(payment.getPaymentTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));
            }
        }

        response.setContentType("application/vnd.ms-excel");
        response.setHeader("Content-disposition", "attachment;filename=Payment.xls");

        workbook.write(response.getOutputStream());
        workbook.close();
    }

    @Override
    public void Delete(IdInput input) {
        paymentMapper.deleteById(input.getId());
    }

    @Override
    public boolean HasPurchasedAiAnalysis(Integer userId) {
        if (userId == null) {
            return false;
        }

        AppUser user = appUserMapper.selectById(userId);
        if (user == null) {
            return false;
        }

        if (user.getHasAiAnalysis() != null && user.getHasAiAnalysis()) {
            return true;
        }

        LambdaQueryWrapper<Payment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Payment::getUserId, userId)
                .eq(Payment::getServiceType, "AI_ANALYSIS")
                .eq(Payment::getPaymentStatus, "SUCCESS");

        Long count = paymentMapper.selectCount(queryWrapper);
        boolean hasPurchased = count > 0;

        if (hasPurchased && (user.getHasAiAnalysis() == null || !user.getHasAiAnalysis())) {
            user.setHasAiAnalysis(true);
            appUserMapper.updateById(user);
        }

        return hasPurchased;
    }

    @Override
    public Map<String, Object> Alipay(PaymentDto input) {
        String orderId = input.getOrderId();
        if (orderId == null || orderId.isEmpty()) {
            orderId = generateOrderId();
        }

        Payment payment = new Payment();
        BeanUtils.copyProperties(input, payment);
        payment.setOrderId(orderId);
        payment.setPaymentStatus("PENDING");
        payment.setCreationTime(LocalDateTime.now());
        payment.setPaymentMethod("ALIPAY");
        payment.setIsRealPayment(!alipayConfig.getSandbox());

        paymentMapper.insert(payment);

        String description = "AI分析服务";
        if ("AI_ANALYSIS".equals(input.getServiceType())) {
            description = "AI分析服务";
        } else {
            description = "支付订单";
        }

        Map<String, Object> result;
        if (alipayConfig.getSandbox()) {
            result = alipayUtil.createSandboxPayOrder(
                    orderId,
                    payment.getAmount().multiply(new BigDecimal("100")).intValue(),
                    description,
                    input.getUserId()
            );
        } else {
            result = alipayUtil.createMiniProgramPay(
                    orderId,
                    payment.getAmount().multiply(new BigDecimal("100")).intValue(),
                    description,
                    input.getUserId()
            );
        }

        return result;
    }

    @Override
    public Map<String, Object> WeChatPay(PaymentDto input) {
        String orderId = input.getOrderId();
        if (orderId == null || orderId.isEmpty()) {
            orderId = generateOrderId();
        }

        Payment payment = new Payment();
        BeanUtils.copyProperties(input, payment);
        payment.setOrderId(orderId);
        payment.setPaymentStatus("PENDING");
        payment.setCreationTime(LocalDateTime.now());
        payment.setPaymentMethod("WECHAT");
        payment.setIsRealPayment(false);

        paymentMapper.insert(payment);

        String description = "AI分析服务";
        if ("AI_ANALYSIS".equals(input.getServiceType())) {
            description = "AI分析服务";
        } else {
            description = "支付订单";
        }

        Map<String, Object> result = weChatPayUtil.createMiniProgramPay(
                orderId,
                payment.getAmount().multiply(new BigDecimal("100")).intValue(),
                description,
                input.getUserId()
        );

        return result;
    }

    @Override
    public String AlipayNotify(HttpServletRequest request) {
        try {
            Map<String, String> params = new HashMap<>();
            Map<String, String[]> requestParams = request.getParameterMap();
            for (String name : requestParams.keySet()) {
                String[] values = requestParams.get(name);
                String valueStr = "";
                for (int i = 0; i < values.length; i++) {
                    valueStr = (i == values.length - 1) ? valueStr + values[i] : valueStr + values[i] + ",";
                }
                params.put(name, valueStr);
            }

            boolean verified = alipayUtil.verifyNotify(params);
            if (!verified) {
                return alipayUtil.buildNotifyResponse(false);
            }

            String outTradeNo = params.get("out_trade_no");
            String tradeNo = params.get("trade_no");
            String tradeStatus = params.get("trade_status");

            if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
                LambdaQueryWrapper<Payment> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(Payment::getOrderId, outTradeNo);
                Payment payment = paymentMapper.selectOne(queryWrapper);

                if (payment != null && !"SUCCESS".equals(payment.getPaymentStatus())) {
                    payment.setPaymentStatus("SUCCESS");
                    payment.setPaymentTime(LocalDateTime.now());
                    payment.setTransactionId(tradeNo);
                    paymentMapper.updateById(payment);

                    if ("AI_ANALYSIS".equals(payment.getServiceType())) {
                        AppUser user = appUserMapper.selectById(payment.getUserId());
                        if (user != null) {
                            user.setHasAiAnalysis(true);
                            appUserMapper.updateById(user);
                        }
                    }
                }
            }

            return alipayUtil.buildNotifyResponse(true);
        } catch (Exception e) {
            e.printStackTrace();
            return alipayUtil.buildNotifyResponse(false);
        }
    }

    @Override
    public String AlipayReturn(HttpServletRequest request) {
        try {
            Map<String, String> params = new HashMap<>();
            Map<String, String[]> requestParams = request.getParameterMap();
            for (String name : requestParams.keySet()) {
                String[] values = requestParams.get(name);
                String valueStr = "";
                for (int i = 0; i < values.length; i++) {
                    valueStr = (i == values.length - 1) ? valueStr + values[i] : valueStr + values[i] + ",";
                }
                params.put(name, valueStr);
            }

            System.out.println("=== AlipayReturn 接收到的参数 ===");
            for (Map.Entry<String, String> entry : params.entrySet()) {
                System.out.println(entry.getKey() + " = " + entry.getValue());
            }

            boolean verified = alipayUtil.verifyNotify(params);
            System.out.println("=== 签名验证结果 === " + verified);
            
            if (!verified) {
                return "签名验证失败";
            }

            String outTradeNo = params.get("out_trade_no");
            String tradeNo = params.get("trade_no");
            String tradeStatus = params.get("trade_status");

            System.out.println("=== 支付信息 ===");
            System.out.println("订单号: " + outTradeNo);
            System.out.println("支付宝交易号: " + tradeNo);
            System.out.println("交易状态: " + tradeStatus);

            if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
                updatePaymentStatus(outTradeNo, tradeNo);
            } else {
                System.out.println("=== 同步通知中无交易状态，主动查询订单状态 ===");
                Map<String, Object> queryResult = alipayUtil.queryOrder(outTradeNo);
                System.out.println("=== 查询结果 === " + queryResult);
                
                if ((Boolean) queryResult.get("success")) {
                    String queriedTradeStatus = (String) queryResult.get("tradeStatus");
                    System.out.println("=== 查询到的交易状态 === " + queriedTradeStatus);
                    
                    if ("TRADE_SUCCESS".equals(queriedTradeStatus) || "TRADE_FINISHED".equals(queriedTradeStatus)) {
                        String queriedTradeNo = (String) queryResult.get("tradeNo");
                        updatePaymentStatus(outTradeNo, queriedTradeNo);
                    }
                }
            }

            return "支付成功，请关闭页面";
        } catch (Exception e) {
            e.printStackTrace();
            return "处理失败";
        }
    }

    private void updatePaymentStatus(String outTradeNo, String tradeNo) {
        LambdaQueryWrapper<Payment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Payment::getOrderId, outTradeNo);
        Payment payment = paymentMapper.selectOne(queryWrapper);

        System.out.println("=== 查询到的支付记录 ===");
        System.out.println("支付记录: " + payment);
        System.out.println("当前支付状态: " + (payment != null ? payment.getPaymentStatus() : "null"));

        if (payment != null && !"SUCCESS".equals(payment.getPaymentStatus())) {
            payment.setPaymentStatus("SUCCESS");
            payment.setPaymentTime(LocalDateTime.now());
            payment.setTransactionId(tradeNo);
            paymentMapper.updateById(payment);
            System.out.println("=== 支付记录已更新 ===");

            if ("AI_ANALYSIS".equals(payment.getServiceType())) {
                AppUser user = appUserMapper.selectById(payment.getUserId());
                if (user != null) {
                    user.setHasAiAnalysis(true);
                    appUserMapper.updateById(user);
                    System.out.println("=== AI分析权限已开通，用户ID: " + user.getId() + " ===");
                }
            }
        } else if (payment != null && "SUCCESS".equals(payment.getPaymentStatus())) {
            System.out.println("=== 订单已经是成功状态，跳过更新 ===");
        }
    }

    @Override
    public String WeChatNotify(HttpServletRequest request) {
        try {
            Map<String, String> params = new HashMap<>();
            Map<String, String[]> requestParams = request.getParameterMap();
            for (String name : requestParams.keySet()) {
                String[] values = requestParams.get(name);
                String valueStr = "";
                for (int i = 0; i < values.length; i++) {
                    valueStr = (i == values.length - 1) ? valueStr + values[i] : valueStr + values[i] + ",";
                }
                params.put(name, valueStr);
            }

            String outTradeNo = params.get("out_trade_no");
            String transactionId = params.get("transaction_id");
            String resultCode = params.get("result_code");

            if ("SUCCESS".equals(resultCode)) {
                LambdaQueryWrapper<Payment> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(Payment::getOrderId, outTradeNo);
                Payment payment = paymentMapper.selectOne(queryWrapper);

                if (payment != null && !"SUCCESS".equals(payment.getPaymentStatus())) {
                    payment.setPaymentStatus("SUCCESS");
                    payment.setPaymentTime(LocalDateTime.now());
                    payment.setTransactionId(transactionId);
                    paymentMapper.updateById(payment);

                    if ("AI_ANALYSIS".equals(payment.getServiceType())) {
                        AppUser user = appUserMapper.selectById(payment.getUserId());
                        if (user != null) {
                            user.setHasAiAnalysis(true);
                            appUserMapper.updateById(user);
                        }
                    }
                }
            }

            return weChatPayUtil.buildNotifyResponse("SUCCESS", "OK");
        } catch (Exception e) {
            e.printStackTrace();
            return weChatPayUtil.buildNotifyResponse("FAIL", "处理失败");
        }
    }

    private String generateOrderId() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        return "PAY" + timestamp + uuid;
    }

    @Override
    public void PaymentPage(String orderId, HttpServletResponse response) throws IOException {
        LambdaQueryWrapper<Payment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Payment::getOrderId, orderId);
        Payment payment = paymentMapper.selectOne(queryWrapper);

        if (payment == null) {
            response.setContentType("text/html;charset=UTF-8");
            response.getWriter().write("<html><body><h1>订单不存在</h1></body></html>");
            return;
        }

        String description = "AI分析服务";
        if ("AI_ANALYSIS".equals(payment.getServiceType())) {
            description = "AI分析服务";
        } else {
            description = "支付订单";
        }

        String formHtml = "";
        if ("ALIPAY".equals(payment.getPaymentMethod())) {
            if (alipayConfig.getSandbox()) {
                Map<String, Object> result = alipayUtil.createPagePay(
                        orderId,
                        payment.getAmount().multiply(new BigDecimal("100")).intValue(),
                        description,
                        "http://localhost:7245/Payment/AlipayReturn"
                );
                if ((Boolean) result.get("success")) {
                    formHtml = (String) result.get("form");
                }
            } else {
                Map<String, Object> result = alipayUtil.createH5Pay(
                        orderId,
                        payment.getAmount().multiply(new BigDecimal("100")).intValue(),
                        description,
                        "http://localhost:7245/Payment/AlipayReturn"
                );
                if ((Boolean) result.get("success")) {
                    formHtml = (String) result.get("form");
                }
            }
        }

        response.setContentType("text/html;charset=UTF-8");
        response.getWriter().write(formHtml);
    }

    @Override
    public Map<String, Object> QueryPaymentStatus(String orderId) {
        Map<String, Object> result = new HashMap<>();

        try {
            LambdaQueryWrapper<Payment> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Payment::getOrderId, orderId);
            Payment payment = paymentMapper.selectOne(queryWrapper);

            if (payment == null) {
                result.put("success", false);
                result.put("errorMsg", "订单不存在");
                return result;
            }

            if ("SUCCESS".equals(payment.getPaymentStatus())) {
                result.put("success", true);
                result.put("paymentStatus", "SUCCESS");
                result.put("message", "订单已支付");
                return result;
            }

            Map<String, Object> queryResult = alipayUtil.queryOrder(orderId);

            if ((Boolean) queryResult.get("success")) {
                String tradeStatus = (String) queryResult.get("tradeStatus");

                if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
                    payment.setPaymentStatus("SUCCESS");
                    payment.setPaymentTime(LocalDateTime.now());
                    payment.setTransactionId((String) queryResult.get("tradeNo"));
                    paymentMapper.updateById(payment);

                    if ("AI_ANALYSIS".equals(payment.getServiceType())) {
                        AppUser user = appUserMapper.selectById(payment.getUserId());
                        if (user != null) {
                            user.setHasAiAnalysis(true);
                            appUserMapper.updateById(user);
                        }
                    }

                    result.put("success", true);
                    result.put("paymentStatus", "SUCCESS");
                    result.put("message", "支付成功，权限已开通");
                } else {
                    result.put("success", true);
                    result.put("paymentStatus", tradeStatus);
                    result.put("message", "订单状态：" + tradeStatus);
                }
            } else {
                result.put("success", false);
                result.put("errorMsg", "查询失败：" + queryResult.get("errorMsg"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("errorMsg", e.getMessage());
        }

        return result;
    }
}
