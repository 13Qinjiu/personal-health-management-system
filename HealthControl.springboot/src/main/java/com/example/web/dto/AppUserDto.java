package com.example.web.dto;

import java.lang.reflect.InvocationTargetException;
import java.time.LocalDateTime;

import org.apache.commons.beanutils.BeanUtils;

import com.example.web.entity.AppUser;
import com.example.web.enums.RoleTypeEnum;
import com.example.web.tools.dto.BaseDto;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;

import lombok.Data;

@Data
public class AppUserDto extends BaseDto {

    /**
     * 账号
     */
    @JsonProperty("UserName")
    private String UserName;
    /**
     * 密码
     */
    @JsonProperty("Password")
    private String Password;
    /**
     * 原始密码
     */
    @JsonProperty("OrginPassword")
    private String OrginPassword;

    /**
     * 邮箱
     */
    @JsonProperty("Email")
    private String Email;
    /**
     * 头像
     */
    @JsonProperty("ImageUrls")
    private String ImageUrls;
    /**
     * 名称
     */
    @JsonProperty("Name")
    private String Name;
    /**
     * 手机号码
     */
    @JsonProperty("PhoneNumber")
    private String PhoneNumber;
    /**
     * 出生年月
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonProperty("Birth")
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    private LocalDateTime Birth;

    /**
     * 账号角色
     */
    @JsonProperty("RoleType")
    private Integer RoleType;

    /**
     * 性别
     */
    @JsonProperty("Gender")
    private String Gender;

    @JsonProperty("RoleTypeFormat")
    public String RoleTypeFormat() {
        return RoleTypeEnum.GetEnum(RoleType).toString();
    };

    /**
     * OpenId
     */
    @JsonProperty("OpenId")
    private String OpenId;

    @JsonProperty("HasAiAnalysis")
    private Boolean HasAiAnalysis;

    @JsonProperty("WxCode")
    private String WxCode;

    @JsonProperty("SmsCode")
    private String SmsCode;

    public AppUser MapToEntity() throws InvocationTargetException, IllegalAccessException {
        AppUser AppUser = new AppUser();
        BeanUtils.copyProperties(AppUser, this);
        return AppUser;
    }

}
