package com.example.web.dto.query;

import java.time.LocalDateTime;

import com.example.web.tools.dto.PagedInput;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class PaymentPagedInput extends PagedInput {
    private Integer Id;

    @JsonProperty("OrderId")
    private String OrderId;

    @JsonProperty("UserId")
    private Integer UserId;

    @JsonProperty("ServiceType")
    private String ServiceType;

    @JsonProperty("PaymentStatus")
    private String PaymentStatus;

    @JsonProperty("IsRealPayment")
    private Boolean IsRealPayment;

    @JsonProperty("CreationTimeStart")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime CreationTimeStart;

    @JsonProperty("CreationTimeEnd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime CreationTimeEnd;

    @JsonProperty("PaymentTimeStart")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime PaymentTimeStart;

    @JsonProperty("PaymentTimeEnd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime PaymentTimeEnd;

    @JsonProperty("AmountMin")
    private java.math.BigDecimal AmountMin;

    @JsonProperty("AmountMax")
    private java.math.BigDecimal AmountMax;
}
