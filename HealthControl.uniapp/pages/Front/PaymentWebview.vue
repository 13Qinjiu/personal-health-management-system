<template>
    <view class="payment-webview">
        <web-view :src="paymentUrl" @message="handleMessage" @load="handleLoad"></web-view>
        <view class="query-status-btn" v-if="orderId">
            <button @click="queryPaymentStatus" :disabled="querying">
                {{ querying ? '查询中...' : '查询支付状态' }}
            </button>
        </view>
    </view>
</template>

<script setup>
import { ref } from 'vue';
import { onLoad } from '@dcloudio/uni-app';
import { Post } from '@/utils/http';

const paymentUrl = ref('');
const orderId = ref('');
const querying = ref(false);
let statusCheckInterval = null;

onLoad((options) => {
    if (options.url && options.orderId) {
        const baseUrl = decodeURIComponent(options.url);
        orderId.value = decodeURIComponent(options.orderId);
        paymentUrl.value = `${baseUrl}?orderId=${orderId.value}`;
        
        startStatusCheck();
    }
});

const handleLoad = () => {
    console.log('webview 加载完成');
};

const handleMessage = (event) => {
    console.log('收到消息:', event.detail.data);
    if (event.detail.data && event.detail.data.length > 0) {
        const data = event.detail.data[0];
        if (data.action === 'paymentSuccess') {
            stopStatusCheck();
            setTimeout(() => {
                uni.navigateBack();
            }, 500);
        }
    }
};

const startStatusCheck = () => {
    if (statusCheckInterval) {
        clearInterval(statusCheckInterval);
    }
    
    statusCheckInterval = setInterval(() => {
        checkPaymentStatus();
    }, 3000);
};

const stopStatusCheck = () => {
    if (statusCheckInterval) {
        clearInterval(statusCheckInterval);
        statusCheckInterval = null;
    }
};

const checkPaymentStatus = async () => {
    if (!orderId.value) return;

    try {
        console.log('开始查询支付状态，订单号:', orderId.value);
        const response = await Post('/Payment/QueryPaymentStatus', { orderId: orderId.value });
        console.log('查询支付状态响应:', response);

        if (response.Success && response.Data && response.Data.paymentStatus === 'SUCCESS') {
            console.log('检测到支付成功，准备返回小程序');
            stopStatusCheck();
            uni.showToast({
                title: '支付成功',
                icon: 'success',
                duration: 1500,
                success: () => {
                    console.log('准备执行 navigateBack');
                    setTimeout(() => {
                        uni.navigateBack({
                            success: () => {
                                console.log('navigateBack 成功');
                            },
                            fail: (err) => {
                                console.error('navigateBack 失败:', err);
                            }
                        });
                    }, 1500);
                }
            });
        } else {
            console.log('支付状态:', response.Data?.paymentStatus);
        }
    } catch (error) {
        console.error('查询支付状态失败:', error);
    }
};

const queryPaymentStatus = async () => {
    if (!orderId.value) {
        uni.showToast({ title: '订单号不存在', icon: 'error' });
        return;
    }

    querying.value = true;

    try {
        const response = await Post('/Payment/QueryPaymentStatus', { orderId: orderId.value });

        if (response.Success && response.Data) {
            uni.showModal({
                title: '查询结果',
                content: response.Data.message,
                showCancel: false,
                success: () => {
                    if (response.Data.paymentStatus === 'SUCCESS') {
                        stopStatusCheck();
                        uni.navigateBack();
                    }
                }
            });
        } else {
            uni.showToast({ title: response.Msg || '查询失败', icon: 'error' });
        }
    } catch (error) {
        console.error('查询支付状态失败:', error);
        uni.showToast({ title: '查询失败', icon: 'error' });
    } finally {
        querying.value = false;
    }
};
</script>

<style scoped lang="scss">
.payment-webview {
    width: 100%;
    height: 100vh;
    position: relative;
}

.query-status-btn {
    position: fixed;
    bottom: 100rpx;
    left: 50%;
    transform: translateX(-50%);
    z-index: 999;
    width: 80%;

    button {
        background-color: #007aff;
        color: white;
        border-radius: 50rpx;
        height: 80rpx;
        line-height: 80rpx;
        font-size: 32rpx;
        border: none;

        &[disabled] {
            background-color: #ccc;
        }
    }
}
</style>
