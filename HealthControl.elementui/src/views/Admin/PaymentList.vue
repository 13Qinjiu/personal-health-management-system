<template>
    <div>
        <el-card class="box-card">
            <div slot="header" class="clearfix">
                <el-row>
                    <el-button type="primary" size="default" @click="SearchClick">
                        <el-icon>
                            <Search />
                        </el-icon>查询
                    </el-button>
                    <el-button type="warning" size="default" @click="ResetClick">
                        <el-icon>
                            <Refresh />
                        </el-icon>清空条件
                    </el-button>
                </el-row>
            </div>
            <div class="margin-top-xs">
                <el-form :inline="true" :model="searchForm" size="default">
                    <el-form-item label="订单号">
                        <el-input v-model="searchForm.OrderId" class="search-input" placeholder="请输入订单号"
                            clearable></el-input>
                    </el-form-item>
                    <el-form-item label="用户ID">
                        <el-input v-model="searchForm.UserId" class="search-input" placeholder="请输入用户ID"
                            clearable></el-input>
                    </el-form-item>
                    <el-form-item label="服务类型">
                        <el-select v-model="searchForm.ServiceType" placeholder="请选择服务类型" clearable filterable>
                            <el-option label="AI分析" value="AI_ANALYSIS"></el-option>
                        </el-select>
                    </el-form-item>
                    <el-form-item label="支付状态">
                        <el-select v-model="searchForm.PaymentStatus" placeholder="请选择支付状态" clearable filterable>
                            <el-option label="待支付" value="PENDING"></el-option>
                            <el-option label="支付成功" value="SUCCESS"></el-option>
                        </el-select>
                    </el-form-item>
                    <el-form-item label="是否真实支付">
                        <el-select v-model="searchForm.IsRealPayment" placeholder="请选择" clearable filterable>
                            <el-option label="否" :value="0"></el-option>
                            <el-option label="是" :value="1"></el-option>
                        </el-select>
                    </el-form-item>
                    <el-form-item label="创建时间">
                        <el-date-picker v-model="creationTimeRange" type="daterange" range-separator="至"
                            start-placeholder="开始日期" end-placeholder="结束日期" value-format="YYYY-MM-DD"
                            @change="handleCreationTimeChange" class="date-range-picker"></el-date-picker>
                    </el-form-item>
                    <el-form-item label="支付时间">
                        <el-date-picker v-model="paymentTimeRange" type="daterange" range-separator="至"
                            start-placeholder="开始日期" end-placeholder="结束日期" value-format="YYYY-MM-DD"
                            @change="handlePaymentTimeChange" class="date-range-picker"></el-date-picker>
                    </el-form-item>
                    <el-form-item label="金额范围">
                        <el-input-number v-model="searchForm.AmountMin" :min="0" :precision="2" placeholder="最小金额"
                            class="amount-input"></el-input-number>
                        <span class="amount-separator">-</span>
                        <el-input-number v-model="searchForm.AmountMax" :min="0" :precision="2" placeholder="最大金额"
                            class="amount-input"></el-input-number>
                    </el-form-item>
                </el-form>
            </div>
        </el-card>

        <PaginationTable ref="PaginationTableId" url="/Payment/List" :column="columnList">
            <template v-slot:header>
                <ExportButton exportUrl="/Payment/Export" :where="searchForm"></ExportButton>
            </template>
            <template v-slot:Operate="scope">
                <el-button type="danger" size="default" class="margin-top-xs" @click="ShowDeleteModal(scope.row.Id)">
                    <el-icon>
                        <Delete />
                    </el-icon>删 除
                </el-button>
            </template>
        </PaginationTable>
    </div>
</template>

<script setup>
import { Post } from '@/api/http';
import { ColumnType } from '@/components/Tables/columnTypes';
import { Delete, Refresh, Search } from '@element-plus/icons-vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { reactive, ref } from 'vue';

const searchForm = reactive({});

const creationTimeRange = ref([]);
const paymentTimeRange = ref([]);
const PaginationTableId = ref(null);

const handleCreationTimeChange = (value) => {
    if (value && value.length === 2) {
        searchForm.CreationTimeStart = value[0] + ' 00:00:00';
        searchForm.CreationTimeEnd = value[1] + ' 23:59:59';
    } else {
        searchForm.CreationTimeStart = undefined;
        searchForm.CreationTimeEnd = undefined;
    }
};

const handlePaymentTimeChange = (value) => {
    if (value && value.length === 2) {
        searchForm.PaymentTimeStart = value[0] + ' 00:00:00';
        searchForm.PaymentTimeEnd = value[1] + ' 23:59:59';
    } else {
        searchForm.PaymentTimeStart = undefined;
        searchForm.PaymentTimeEnd = undefined;
    }
};

const columnList = ref([
    {
        key: "Id",
        hidden: true,
    },
    {
        key: "OrderId",
        title: "订单号",
        type: ColumnType.SHORTTEXT,
    },
    {
        key: "UserId",
        title: "用户ID",
        type: ColumnType.SHORTTEXT,
    },
    {
        key: "ServiceType",
        title: "服务类型",
        type: ColumnType.SHORTTEXT,
        template: function (row) {
            if (row.ServiceType === 'AI_ANALYSIS') {
                return 'AI分析';
            }
            return row.ServiceType;
        },
    },
    {
        key: "Amount",
        title: "支付金额",
        type: ColumnType.SHORTTEXT,
        template: function (row) {
            return '¥' + (row.Amount || '0.00');
        },
    },
    {
        key: "PaymentMethod",
        title: "支付方式",
        type: ColumnType.SHORTTEXT,
        template: function (row) {
            if (row.PaymentMethod === 'WECHAT') {
                return '微信支付';
            }
            return row.PaymentMethod;
        },
    },
    {
        key: "PaymentStatus",
        title: "支付状态",
        type: ColumnType.VHTML,
        template: function (row) {
            if (row.PaymentStatus === 'PENDING') {
                return '<span style="color: #E6A23C;">待支付</span>';
            } else if (row.PaymentStatus === 'SUCCESS') {
                return '<span style="color: #67C23A;">支付成功</span>';
            }
            return row.PaymentStatus;
        },
    },
    {
        key: "IsRealPayment",
        title: "是否真实支付",
        type: ColumnType.SHORTTEXT,
        template: function (row) {
            return row.IsRealPayment ? '是' : '否';
        },
    },
    {
        key: "CreationTime",
        title: "创建时间",
        sort: true,
        type: ColumnType.DATE,
    },
    {
        key: "PaymentTime",
        title: "支付时间",
        sort: true,
        type: ColumnType.DATE,
    },
    {
        title: "操作",
        width: "150px",
        key: "Operate",
        type: ColumnType.USERDEFINED,
    },
]);

const SearchClick = () => {
    PaginationTableId.value.Reload(searchForm);
};

const ResetClick = () => {
    creationTimeRange.value = [];
    paymentTimeRange.value = [];
    Object.keys(searchForm).forEach(key => {
        searchForm[key] = undefined;
    });
    PaginationTableId.value.Reload(searchForm);
};

const ShowDeleteModal = (id) => {
    ElMessageBox.confirm('确定要删除这条支付记录吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
    }).then(async () => {
        const { Success } = await Post('/Payment/Delete', { Id: id });
        if (Success) {
            ElMessage.success('删除成功');
            PaginationTableId.value.Reload(searchForm);
        } else {
            ElMessage.error('删除失败');
        }
    }).catch(() => {});
};
</script>

<style scoped>
.search-input {
    width: 200px;
}
.el-select {
    width: 250px;
}
.date-range-picker {
    width: 280px;
}
.amount-input {
    width: 120px;
}
.amount-separator {
    margin: 0 10px;
    color: #909399;
}
</style>
