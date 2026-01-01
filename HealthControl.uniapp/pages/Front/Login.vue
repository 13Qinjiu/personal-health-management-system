<template>
    <view class="login-container">
        <!-- 健康主题背景 -->
        <view class="bg-decoration">
            <view class="health-circle health-circle-1"></view>
            <view class="health-circle health-circle-2"></view>
        </view>

        <!-- 顶部Logo和标题区域 -->
        <view class="header-section">
            <view class="logo-wrapper">
                <view class="health-icon">🩺</view>
            </view>
            <text class="app-title">健康管理</text>
            <text class="app-subtitle">守护您的健康每一天</text>
        </view>

        <!-- 登录表单区域 -->
        <view class="form-section">
            <view class="form-container">
                <!-- 登录方式切换 -->
                <view class="login-type-tabs">
                    <view class="tab-item" :class="{ active: loginType === 'account' }" @click="switchLoginType('account')">
                        <text class="tab-text">账号登录</text>
                    </view>
                    <view class="tab-item" :class="{ active: loginType === 'phone' }" @click="switchLoginType('phone')">
                        <text class="tab-text">手机登录</text>
                    </view>
                </view>

                <form class="login-form">
                    <!-- 账号登录表单 -->
                    <view v-if="loginType === 'account'" class="account-login-form">
                        <!-- 用户名输入框 -->
                        <view class="form-group">
                            <view class="input-wrapper">
                                <view class="input-icon">👤</view>
                                <input type="text" v-model="formData.UserName" placeholder="请输入用户名" class="form-input" />
                            </view>
                        </view>

                        <!-- 密码输入框 -->
                        <view class="form-group">
                            <view class="input-wrapper">
                                <view class="input-icon">🔒</view>
                                <input type="password" v-model="formData.Password" placeholder="请输入密码" class="form-input"
                                    password="true" />
                            </view>
                        </view>

                        <!-- 用户角色选择 -->
                        <view class="form-group">
                            <view class="role-wrapper">
                                <text class="role-label">用户角色</text>
                                <uni-data-checkbox v-model="formData.RoleType" :localdata="RoleTypeList"
                                    class="role-checkbox" />
                            </view>
                        </view>

                        <!-- 登录按钮 -->
                        <button class="login-button" @click="Login">
                            <text class="button-text">登录</text>
                        </button>
                    </view>

                    <!-- 手机验证码登录表单 -->
                    <view v-if="loginType === 'phone'" class="phone-login-form">
                        <!-- 手机号输入框 -->
                        <view class="form-group">
                            <view class="input-wrapper">
                                <view class="input-icon">📱</view>
                                <input type="text" v-model="phoneFormData.PhoneNumber" placeholder="请输入手机号" class="form-input" maxlength="11" />
                            </view>
                        </view>

                        <!-- 验证码输入框 -->
                        <view class="form-group">
                            <view class="input-wrapper code-input-wrapper">
                                <view class="input-icon">🔐</view>
                                <input type="text" v-model="phoneFormData.SmsCode" placeholder="请输入验证码" class="form-input" maxlength="6" />
                                <button class="send-code-btn" :class="{ disabled: isCountingDown }" @click="sendSmsCode" :disabled="isCountingDown">
                                    <text class="send-code-text">{{ isCountingDown ? countdown + 's' : '获取验证码' }}</text>
                                </button>
                            </view>
                        </view>

                        <!-- 用户角色选择 -->
                        <view class="form-group">
                            <view class="role-wrapper">
                                <text class="role-label">用户角色</text>
                                <uni-data-checkbox v-model="phoneFormData.RoleType" :localdata="RoleTypeList"
                                    class="role-checkbox" />
                            </view>
                        </view>

                        <!-- 登录按钮 -->
                        <button class="login-button" @click="loginByPhone">
                            <text class="button-text">登录</text>
                        </button>
                    </view>

                    <!-- 底部操作链接 -->
                    <view class="action-links">
                        <text class="link-text" @click="ForgetPassword">忘记密码？</text>
                        <text class="link-text register-text" @click="Reg">立即注册</text>
                    </view>
                </form>

                <!-- 其他登录方式 -->
                <view class="other-login-section">
                    <view class="divider-line">
                        <text class="divider-text">其他登录方式</text>
                    </view>
                    <view class="login-methods">
                        <view class="login-method" @click="otherLogin(0)">
                            <view class="method-icon-bg">
                                <image class="method-icon" src="/assets/wx.png"></image>
                            </view>
                            <text class="method-label">微信登录</text>
                        </view>
                    </view>
                </view>
            </view>
        </view>
    </view>
</template>

<script setup>
import { useCommonStore } from "@/store";
import { Post } from "@/utils/http";
import { SetLoginToken } from "@/utils/cache";
import { onLoad } from "@dcloudio/uni-app";
import { ref } from 'vue';
import { GetLoginCode } from "@/utils/comm";


// 响应式数据
const formData = ref({
    UserName: "",
    Password: "",
    RoleType: "2"
})
const phoneFormData = ref({
    PhoneNumber: "",
    SmsCode: "",
    RoleType: "2"
})
const RoleTypeList = ref([])
const commonStore = useCommonStore()
const loginType = ref('account')
const isCountingDown = ref(false)
const countdown = ref(60)


// 获取角色列表
const GetRoleTypeListApi = async () => {
    const { Data: { Items } } = await Post("/Select/RoleType")
    RoleTypeList.value = Items.filter(item => item.Code != 1).map(item => ({
        text: item.Name,
        value: item.Code
    }))
    console.log(RoleTypeList.value)
}

// 切换登录方式
const switchLoginType = (type) => {
    loginType.value = type
}

// 登录方法
const Login = async () => {
    if (!formData.value.UserName) {
        uni.showToast({
            title: "请输入账户",
            icon: "none"
        })
        return
    }
    if (!formData.value.Password) {
        uni.showToast({
            title: "请输入密码",
            icon: "none"
        })
        return
    }

    const { Data, Success } = await commonStore.Login(formData.value)

    if (Success) {
        await commonStore.GetInfo()
        uni.reLaunch({
            url: "/pages/Front/Index"
        })
    }
}

// 发送验证码
const sendSmsCode = async () => {
    if (!phoneFormData.value.PhoneNumber) {
        uni.showToast({
            title: "请输入手机号",
            icon: "none"
        })
        return
    }
    if (!/^1[3-9]\d{9}$/.test(phoneFormData.value.PhoneNumber)) {
        uni.showToast({
            title: "手机号格式不正确",
            icon: "none"
        })
        return
    }

    try {
        await Post("/User/SendSmsCode", { PhoneNumber: phoneFormData.value.PhoneNumber })
        uni.showToast({
            title: "验证码已发送",
            icon: "success"
        })
        isCountingDown.value = true
        countdown.value = 60
        const timer = setInterval(() => {
            countdown.value--
            if (countdown.value <= 0) {
                clearInterval(timer)
                isCountingDown.value = false
            }
        }, 1000)
    } catch (error) {
        console.error(error)
    }
}

// 手机验证码登录
const loginByPhone = async () => {
    if (!phoneFormData.value.PhoneNumber) {
        uni.showToast({
            title: "请输入手机号",
            icon: "none"
        })
        return
    }
    if (!phoneFormData.value.SmsCode) {
        uni.showToast({
            title: "请输入验证码",
            icon: "none"
        })
        return
    }

    const { Data, Success } = await Post("/User/SignInByPhone", phoneFormData.value)

    if (Success) {
        SetLoginToken(Data)
        commonStore.Token = Data
        await commonStore.GetInfo()
        uni.reLaunch({
            url: "/pages/Front/Index"
        })
    }
}

// 忘记密码
const ForgetPassword = () => {
    uni.redirectTo({
        url: "/pages/Front/ForgetPassword"
    })
}

// 注册方法
const Reg = () => {
    uni.redirectTo({
        url: "/pages/Front/Register"
    })
}

// 其他登录方式
const otherLogin = async (type) => {
    if (type == 0) {
        // #ifdef H5
        uni.showToast({
            title: "H5不支持微信登录",
            icon: "none"
        })
        return
        // #endif
        uni.showLoading({
            title: "正在登录中~"
        })
        let WxCode = null

        await GetLoginCode().then(code => {
            WxCode = code
        })

        const { Data, Success } = await commonStore.Login({
            WxCode: WxCode,
        })

        uni.hideLoading()
        if (Success) {
            await commonStore.GetInfo()
            uni.reLaunch({
                url: "/pages/Front/Index"
            })
        }
    } else {
        uni.$comm.ShowToast("该方式还未实现,尽情期待！")
    }
}


onLoad(() => {
    GetRoleTypeListApi()
})
</script>

<style scoped>
/* 全局页面样式 */
page {
    background-color: #f8fffe;
}

/* 登录容器 - 健康主题背景 */
.login-container {
    min-height: 100vh;
    background: linear-gradient(135deg, #e8f8f5 0%, #f0fdf4 50%, #ffffff 100%);
    position: relative;
    overflow: hidden;
}

/* 健康主题背景装饰 */
.bg-decoration {
    position: absolute;
    width: 100%;
    height: 100%;
    pointer-events: none;
    z-index: 0;
}

.health-circle {
    position: absolute;
    border-radius: 50%;
    opacity: 0.08;
    background: linear-gradient(45deg, #10b981, #34d399);
}

.health-circle-1 {
    width: 500rpx;
    height: 500rpx;
    top: -150rpx;
    right: -150rpx;
    animation: gentle-float 15s ease-in-out infinite;
}

.health-circle-2 {
    width: 300rpx;
    height: 300rpx;
    bottom: -100rpx;
    left: -100rpx;
    animation: gentle-float 20s ease-in-out infinite reverse;
}

/* 顶部标题区域 */
.header-section {
    padding: 120rpx 0 80rpx;
    text-align: center;
    position: relative;
    z-index: 1;
}

.logo-wrapper {
    margin-bottom: 40rpx;
}

.health-icon {
    font-size: 120rpx;
    background: linear-gradient(135deg, #10b981, #34d399);
    background-clip: text;
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    filter: drop-shadow(0 4rpx 8rpx rgba(16, 185, 129, 0.2));
}

.app-title {
    display: block;
    font-size: 48rpx;
    font-weight: 600;
    color: #065f46;
    margin-bottom: 16rpx;
    letter-spacing: 2rpx;
}

.app-subtitle {
    display: block;
    font-size: 28rpx;
    color: #6b7280;
    opacity: 0.8;
}

/* 表单区域 */
.form-section {
    position: relative;
    z-index: 1;
    padding: 0 40rpx;
}

.form-container {
    background: rgba(255, 255, 255, 0.95);
    border-radius: 24rpx;
    padding: 40rpx 40rpx 60rpx;
    box-shadow: 0 8rpx 32rpx rgba(0, 0, 0, 0.06);
    backdrop-filter: blur(10px);
    border: 1px solid rgba(255, 255, 255, 0.8);
}

/* 登录方式切换标签 */
.login-type-tabs {
    display: flex;
    margin-bottom: 40rpx;
    border-bottom: 1px solid #e5e7eb;
}

.tab-item {
    flex: 1;
    text-align: center;
    padding: 24rpx 0;
    position: relative;
}

.tab-text {
    font-size: 32rpx;
    color: #6b7280;
    font-weight: 500;
    transition: all 0.3s ease;
}

.tab-item.active .tab-text {
    color: #10b981;
    font-weight: 600;
}

.tab-item.active::after {
    content: '';
    position: absolute;
    bottom: -1px;
    left: 50%;
    transform: translateX(-50%);
    width: 60rpx;
    height: 4rpx;
    background: #10b981;
    border-radius: 2rpx;
}

/* 表单样式 */
.login-form {
    width: 100%;
}

.form-group {
    margin-bottom: 40rpx;
}

.input-wrapper {
    display: flex;
    align-items: center;
    background: #f9fafb;
    border: 1px solid #e5e7eb;
    border-radius: 12rpx;
    padding: 0 24rpx;
    transition: all 0.3s ease;
}

.input-wrapper:focus-within {
    border-color: #10b981;
    background: #ffffff;
    box-shadow: 0 0 0 3rpx rgba(16, 185, 129, 0.1);
}

.input-icon {
    font-size: 32rpx;
    color: #6b7280;
    margin-right: 16rpx;
}

.form-input {
    flex: 1;
    height: 88rpx;
    font-size: 32rpx;
    color: #374151;
    background: transparent;
    border: none;
}

.form-input::placeholder {
    color: #9ca3af;
}

/* 验证码输入框 */
.code-input-wrapper {
    padding-right: 8rpx;
}

.send-code-btn {
    background: linear-gradient(135deg, #10b981, #34d399);
    border: none;
    border-radius: 8rpx;
    padding: 16rpx 24rpx;
    margin-left: 16rpx;
    height: 64rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    transition: all 0.3s ease;
}

.send-code-btn.disabled {
    background: #d1d5db;
    opacity: 0.6;
}

.send-code-text {
    color: #ffffff;
    font-size: 24rpx;
    font-weight: 500;
}

/* 角色选择区域 */
.role-wrapper {
    padding: 24rpx;
    background: #f9fafb;
    border-radius: 12rpx;
    border: 1px solid #e5e7eb;
}

.role-label {
    display: block;
    font-size: 28rpx;
    color: #374151;
    margin-bottom: 16rpx;
    font-weight: 500;
}

.role-checkbox {
    width: 100%;
}

/* 登录按钮 */
.login-button {
    width: 100%;
    height: 88rpx;
    background: linear-gradient(135deg, #10b981, #34d399);
    border: none;
    border-radius: 44rpx;
    margin: 40rpx 0 30rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    box-shadow: 0 8rpx 24rpx rgba(16, 185, 129, 0.3);
    transition: all 0.3s ease;
}

.login-button:active {
    transform: translateY(2rpx);
    box-shadow: 0 4rpx 12rpx rgba(16, 185, 129, 0.2);
}

.button-text {
    color: #ffffff;
    font-size: 32rpx;
    font-weight: 600;
    letter-spacing: 2rpx;
}

/* 底部操作链接 */
.action-links {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-top: 30rpx;
    padding: 0 8rpx;
}

.link-text {
    font-size: 28rpx;
    color: #6b7280;
    transition: color 0.3s ease;
}

.register-text {
    color: #10b981;
    font-weight: 500;
}

.link-text:active {
    color: #10b981;
}

/* 其他登录方式 */
.other-login-section {
    margin-top: 60rpx;
    text-align: center;
}

.divider-line {
    position: relative;
    margin-bottom: 40rpx;
}

.divider-line::before {
    content: '';
    position: absolute;
    top: 50%;
    left: 0;
    right: 0;
    height: 1rpx;
    background: #e5e7eb;
}

.divider-text {
    display: inline-block;
    background: rgba(255, 255, 255, 0.95);
    padding: 0 20rpx;
    font-size: 24rpx;
    color: #9ca3af;
    position: relative;
    z-index: 1;
}

.login-methods {
    display: flex;
    justify-content: center;
}

.login-method {
    text-align: center;
    padding: 20rpx;
}

.method-icon-bg {
    width: 80rpx;
    height: 80rpx;
    background: #ffffff;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    margin: 0 auto 12rpx;
    box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.08);
    border: 1px solid #f3f4f6;
    transition: all 0.3s ease;
}

.method-icon-bg:active {
    transform: scale(0.95);
    box-shadow: 0 2rpx 6rpx rgba(0, 0, 0, 0.1);
}

.method-icon {
    width: 40rpx;
    height: 40rpx;
}

.method-label {
    font-size: 24rpx;
    color: #6b7280;
    display: block;
}

/* 动画效果 */
@keyframes gentle-float {

    0%,
    100% {
        transform: translateY(0) rotate(0deg);
    }

    50% {
        transform: translateY(-30rpx) rotate(3deg);
    }
}

/* 响应式适配 */
@media (max-width: 750rpx) {
    .form-container {
        margin: 0 20rpx;
        padding: 50rpx 30rpx;
    }

    .header-section {
        padding: 100rpx 0 60rpx;
    }

    .health-icon {
        font-size: 100rpx;
    }

    .app-title {
        font-size: 42rpx;
    }
}
</style>