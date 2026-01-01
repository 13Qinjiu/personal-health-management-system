<template>
    <view class="payment-popup" v-if="visible" @click="handleMaskClick">
        <view class="popup-content" @click.stop>
            <view class="popup-header">
                <text class="popup-title">AI分析服务</text>
                <view class="close-btn" @click="handleClose">
                    <text class="close-icon">×</text>
                </view>
            </view>

            <view class="popup-body">
                <view class="service-info">
                    <view class="service-icon">🤖</view>
                    <text class="service-name">AI健康分析</text>
                    <text class="service-desc">基于您的健康数据，AI将为您提供专业的健康分析报告和建议</text>
                </view>

                <view class="price-section">
                    <view class="price-label">服务价格</view>
                    <view class="price-value">
                        <text class="price-symbol">¥</text>
                        <text class="price-number">0.01</text>
                    </view>
                </view>

                <view class="payment-method">
                    <view class="method-title">支付方式</view>
                    <view class="method-item alipay" :class="{ active: selectedPaymentMethod === 'ALIPAY' }" @click="selectPaymentMethod('ALIPAY')">
                        <view class="method-icon">
                            <image :src="paymenticon" class="menu-icon"></image>
                        </view>
                        <text class="method-name">支付宝支付</text>
                        <view class="method-check" v-if="selectedPaymentMethod === 'ALIPAY'">
                            <text class="check-icon">✓</text>
                        </view>
                    </view>
                    <view class="method-item wechat" :class="{ active: selectedPaymentMethod === 'WECHAT' }" @click="selectPaymentMethod('WECHAT')">
                        <view class="method-icon">
                            <image :src="wechaticon" class="menu-icon"></image>
                        </view>
                        <text class="method-name">微信支付</text>
                        <view class="method-check" v-if="selectedPaymentMethod === 'WECHAT'">
                            <text class="check-icon">✓</text>
                        </view>
                    </view>
                </view>
            </view>

            <view class="popup-footer">
                <button class="pay-btn" @click="handlePay" :disabled="isPaying">
                    {{ isPaying ? '支付中...' : '立即支付' }}
                </button>
            </view>
        </view>
    </view>
</template>

<script setup>
import { ref, watch } from 'vue';
import { useCommonStore } from '@/store';
import { Post } from '@/utils/http';
import paymenticon from '@/assets/支付宝.png'
import wechaticon from '@/assets/wx.png'

const props = defineProps({
    visible: {
        type: Boolean,
        default: false
    }
});

const emit = defineEmits(['update:visible', 'success']);

const commonStore = useCommonStore();
const isPaying = ref(false);
const selectedPaymentMethod = ref('ALIPAY');

const selectPaymentMethod = (method) => {
    selectedPaymentMethod.value = method;
};

const handleClose = () => {
    emit('update:visible', false);
};

const handleMaskClick = () => {
    handleClose();
};

const handlePay = async () => {
    if (isPaying.value) return;

    isPaying.value = true;

    try {
        const apiUrl = selectedPaymentMethod.value === 'ALIPAY' ? '/Payment/Alipay' : '/Payment/WeChatPay';
        const isRealPayment = selectedPaymentMethod.value === 'ALIPAY';

        const { Data: payParams } = await Post(apiUrl, {
            UserId: commonStore.UserId,
            ServiceType: 'AI_ANALYSIS',
            Amount: 0.01,
            PaymentMethod: selectedPaymentMethod.value,
            IsRealPayment: isRealPayment
        });

        if (payParams && payParams.success) {
            if (payParams.sandbox) {
                uni.showModal({
                    title: '沙箱支付',
                    content: '即将跳转到支付宝沙箱环境完成支付',
                    showCancel: true,
                    confirmText: '去支付',
                    success: (res) => {
                        if (res.confirm) {
                            const baseUrl = 'http://localhost:7245/Payment/PaymentPage';
                            uni.navigateTo({
                                url: `/pages/Front/PaymentWebview?url=${encodeURIComponent(baseUrl)}&orderId=${encodeURIComponent(payParams.outTradeNo)}`
                            });
                        }
                    }
                });
            } else {
                const tradeNo = payParams.tradeNo;
                const outTradeNo = payParams.outTradeNo;

                uni.showModal({
                    title: '支付提示',
                    content: selectedPaymentMethod.value === 'ALIPAY' ? '请在支付宝环境中完成支付' : '请在微信环境中完成支付',
                    showCancel: false,
                    success: () => {
                        uni.showToast({
                            title: '支付订单已创建',
                            icon: 'success'
                        });
                        emit('update:visible', false);
                        emit('success');
                    }
                });
            }
        } else {
            uni.showToast({
                title: payParams?.errorMsg || '获取支付参数失败',
                icon: 'error'
            });
        }
    } catch (error) {
        console.error('支付失败:', error);
        uni.showToast({
            title: '支付失败',
            icon: 'error'
        });
    } finally {
        isPaying.value = false;
    }
};

watch(() => props.visible, (newVal) => {
    if (newVal) {
        isPaying.value = false;
        selectedPaymentMethod.value = 'ALIPAY';
    }
});
</script>

<style scoped lang="scss">
.payment-popup {
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: rgba(0, 0, 0, 0.5);
    display: flex;
    align-items: flex-end;
    justify-content: center;
    z-index: 9999;
}

.popup-content {
    width: 100%;
    background: white;
    border-radius: 32upx 32upx 0 0;
    max-height: 80vh;
    overflow-y: auto;
    animation: slideUp 0.3s ease-out;
}
.menu-icon {
	width: 80rpx;
	height: 80rpx;
	margin-bottom: 16rpx;
}

@keyframes slideUp {
    from {
        transform: translateY(100%);
    }
    to {
        transform: translateY(0);
    }
}

.popup-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 32upx;
    border-bottom: 1upx solid #f0f0f0;
}

.popup-title {
    font-size: 36upx;
    font-weight: 600;
    color: #333;
}

.close-btn {
    width: 48upx;
    height: 48upx;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 50%;
    background: #f5f5f5;
}

.close-icon {
    font-size: 48upx;
    color: #999;
    line-height: 1;
}

.popup-body {
    padding: 32upx;
}

.service-info {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 32upx 0;
    border-bottom: 1upx solid #f0f0f0;
}

.service-icon {
    font-size: 80upx;
    margin-bottom: 16upx;
}

.service-name {
    font-size: 32upx;
    font-weight: 600;
    color: #333;
    margin-bottom: 8upx;
}

.service-desc {
    font-size: 24upx;
    color: #999;
    text-align: center;
    line-height: 1.5;
}

.price-section {
    padding: 32upx 0;
    border-bottom: 1upx solid #f0f0f0;
    text-align: center;
}

.price-label {
    font-size: 24upx;
    color: #999;
    margin-bottom: 16upx;
}

.price-value {
    display: flex;
    align-items: baseline;
    justify-content: center;
}

.price-symbol {
    font-size: 32upx;
    color: #ff6b6b;
    font-weight: 600;
}

.price-number {
    font-size: 64upx;
    color: #ff6b6b;
    font-weight: 600;
}

.payment-method {
    padding: 32upx 0;
}

.method-title {
    font-size: 28upx;
    color: #333;
    margin-bottom: 24upx;
}

.method-item {
    display: flex;
    align-items: center;
    padding: 24upx;
    border: 2upx solid #e0e0e0;
    border-radius: 16upx;
    background: #fafafa;
    margin-bottom: 16upx;
    cursor: pointer;
    transition: all 0.3s;
}

.method-item:last-child {
    margin-bottom: 0;
}

.method-item.alipay {
    border-color: #1677ff;
    background: #e6f7ff;
}

.method-item.wechat {
    border-color: #07c160;
    background: #e6ffed;
}

.method-item.active {
    border-width: 3upx;
}

.method-icon {
    width: 64upx;
    height: 64upx;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 12upx;
    background: white;
    margin-right: 16upx;
}

.method-icon .icon {
    font-size: 40upx;
}

.method-name {
    flex: 1;
    font-size: 28upx;
    color: #333;
}

.method-check {
    width: 40upx;
    height: 40upx;
    border-radius: 50%;
    background: #1677ff;
    display: flex;
    align-items: center;
    justify-content: center;
}

.method-item.wechat .method-check {
    background: #07c160;
}

.check-icon {
    color: white;
    font-size: 24upx;
    font-weight: 600;
}

.popup-footer {
    padding: 32upx;
    border-top: 1upx solid #f0f0f0;
}

.pay-btn {
    width: 100%;
    height: 88upx;
    background: linear-gradient(135deg, #1677ff 0%, #0958d9 100%);
    color: white;
    border: none;
    border-radius: 44upx;
    font-size: 32upx;
    font-weight: 600;
    display: flex;
    align-items: center;
    justify-content: center;
}

.pay-btn:disabled {
    opacity: 0.6;
}

.pay-btn:active {
    opacity: 0.8;
}
</style>
