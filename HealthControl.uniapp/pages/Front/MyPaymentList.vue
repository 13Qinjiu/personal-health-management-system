<template>
    <view>
        <!-- 导航栏 -->
        <uni-nav-bar dark :fixed="true" shadow background-color="var(--primary-color)" status-bar left-icon="left"
            left-text="返回" @clickLeft="goBack" title="付费记录" />

        <!-- 支付记录列表 -->
        <view class="payment-container">
            <view v-if="PaymentList.length === 0" class="empty-state">
                <text class="empty-text">暂无付费记录</text>
            </view>

            <view v-for="payment in PaymentList" :key="payment.Id" class="payment-item">
                <!-- 支付信息 -->
                <view class="payment-content">
                    <!-- 服务类型和状态 -->
                    <view class="payment-header">
                        <text class="service-type">{{ payment.ServiceType }}</text>
                        <text class="payment-status"
                            :class="{ 'status-paid': payment.PaymentStatus === 'PAID', 'status-pending': payment.PaymentStatus !== 'PAID' }">
                            {{ formatPaymentStatus(payment.PaymentStatus) }}
                        </text>
                    </view>

                    <!-- 订单号 -->
                    <view class="payment-info">
                        <text class="info-label">订单号:</text>
                        <text class="info-value">{{ payment.OrderId }}</text>
                    </view>

                    <!-- 支付金额 -->
                    <view class="payment-info">
                        <text class="info-label">支付金额:</text>
                        <text class="info-value amount">¥{{ payment.Amount }}</text>
                    </view>

                    <!-- 支付方式 -->
                    <view class="payment-info">
                        <text class="info-label">支付方式:</text>
                        <text class="info-value">{{ formatPaymentMethod(payment.PaymentMethod) }}</text>
                    </view>

                    <!-- 支付时间 -->
                    <text class="payment-time">{{ payment.PaymentTime || '未支付' }}</text>
                </view>
            </view>
        </view>
    </view>
</template>

<script setup>
import { useCommonStore } from '@/store';
import { Post } from '@/utils/http';
import { onLoad, onShow } from "@dcloudio/uni-app";
import { computed, reactive, ref } from 'vue';

const commonStore = useCommonStore();
const Token = computed(() => commonStore.Token)
const UserInfo = computed(() => commonStore.UserInfo)
const RoleType = computed(() => commonStore.RoleType)
const UserId = computed(() => commonStore.UserId)

const PaymentList = ref([]);

const where = reactive({
    UserId: UserId.value,
    PageIndex: 1,
    PageSize: 100
});

onLoad(async (option) => {
});

onShow(async () => {
    GetPaymentListApi();
});

const goBack = () => {
    uni.navigateBack();
};

const GetPaymentListApi = async () => {
    try {
        let {
            Data: {
                Items
            }
        } = await Post('/Payment/List', where);
        PaymentList.value = Items;
    } catch (error) {
        console.error('获取付费记录失败:', error);
        uni.showToast({
            title: '获取数据失败',
            icon: 'none'
        });
    }
}

const formatPaymentStatus = (status) => {
    if (status === 'PAID') {
        return '已支付';
    } else if (status === 'PENDING') {
        return '待支付';
    } else if (status === 'CANCELLED') {
        return '已取消';
    } else if (status === 'REFUNDED') {
        return '已退款';
    }
    return status || '未知';
}

const formatPaymentMethod = (method) => {
    if (method === 'ALIPAY') {
        return '支付宝';
    } else if (method === 'WECHAT') {
        return '微信支付';
    } else if (method === 'MOCK') {
        return '模拟支付';
    }
    return method || '未知';
}
</script>

<style scoped lang="scss">
.payment-container {
    padding: 20upx 40upx 160upx;
    min-height: calc(100vh - 360upx);
}

.empty-state {
    display: flex;
    justify-content: center;
    align-items: center;
    height: 600upx;

    .empty-text {
        color: #999;
        font-size: 32upx;
    }
}

.payment-item {
    background: #fff;
    border-radius: 24upx;
    margin-bottom: 32upx;
    padding: 32upx;
    box-shadow: 0 4upx 16upx rgba(0, 0, 0, 0.1);
}

.payment-content {
    display: flex;
    flex-direction: column;
}

.payment-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24upx;
}

.service-type {
    font-size: 32upx;
    font-weight: bold;
    color: #333;
}

.payment-status {
    font-size: 24upx;
    padding: 8upx 20upx;
    border-radius: 12upx;
    color: #fff;

    &.status-paid {
        background: #34c759;
    }

    &.status-pending {
        background: #ff9500;
    }
}

.payment-info {
    display: flex;
    align-items: center;
    margin-bottom: 16upx;

    .info-label {
        font-size: 26upx;
        color: #666;
        width: 160upx;
    }

    .info-value {
        font-size: 26upx;
        color: #333;
        flex: 1;

        &.amount {
            font-weight: bold;
            color: #ff3b30;
            font-size: 28upx;
        }
    }
}

.payment-time {
    font-size: 24upx;
    color: #999;
    margin-top: 16upx;
    text-align: right;
}
</style>
