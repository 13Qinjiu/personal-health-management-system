package com.example.web.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("payment")
public class Payment extends BaseEntity {

    @TableField("OrderId")
    private String OrderId;

    @TableField("UserId")
    private Integer UserId;

    @TableField("ServiceType")
    private String ServiceType;

    @TableField("Amount")
    private BigDecimal Amount;

    @TableField("PaymentMethod")
    private String PaymentMethod;

    @TableField("PaymentStatus")
    private String PaymentStatus;

    @TableField("IsRealPayment")
    private Boolean IsRealPayment;

    @TableField("PaymentTime")
    private LocalDateTime PaymentTime;

    @TableField("TransactionId")
    private String TransactionId;
}
