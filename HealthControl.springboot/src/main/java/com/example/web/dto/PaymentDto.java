package com.example.web.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.example.web.entity.Payment;
import com.example.web.tools.dto.BaseDto;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;

import lombok.Data;

@Data
public class PaymentDto extends BaseDto {

    @JsonProperty("OrderId")
    private String OrderId;

    @JsonProperty("UserId")
    private Integer UserId;

    @JsonProperty("UserName")
    private String UserName;

    @JsonProperty("ServiceType")
    private String ServiceType;

    @JsonProperty("Amount")
    private BigDecimal Amount;

    @JsonProperty("PaymentMethod")
    private String PaymentMethod;

    @JsonProperty("PaymentStatus")
    private String PaymentStatus;

    @JsonProperty("IsRealPayment")
    private Boolean IsRealPayment;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonProperty("PaymentTime")
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    private LocalDateTime PaymentTime;

    @JsonProperty("TransactionId")
    private String TransactionId;
}
