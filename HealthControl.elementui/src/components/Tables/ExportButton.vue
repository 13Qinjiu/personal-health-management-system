<template>
    <el-button type="success" size="mini" @click="handleExport" :loading="exporting">
        <el-icon>
            <Download />
        </el-icon>{{ exporting ? '导出中...' : '导 出' }}
    </el-button>
</template>

<script setup>
import { Download } from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';
import { ref } from 'vue';

const exporting = ref(false);

const props = defineProps({
    exportUrl: {
        type: String,
        required: true
    },
    where: {
        type: Object,
        default: () => ({})
    }
});

const handleExport = async () => {
    if (exporting.value) return;
    
    exporting.value = true;
    try {
        const query = encodeURIComponent(JSON.stringify(props.where));
        const exportUrl = `${import.meta.env.VITE_API_BASE_URL}${props.exportUrl}?query=${query}`;

        const response = await fetch(exportUrl);
        
        if (!response.ok) {
            throw new Error(`导出失败: ${response.status} ${response.statusText}`);
        }

        const blob = await response.blob();
        
        if (blob.size === 0) {
            throw new Error('导出文件为空');
        }

        const contentDisposition = response.headers.get('Content-Disposition');
        let filename = '导出数据.xlsx';
        if (contentDisposition) {
            const filenameMatch = contentDisposition.match(/filename[^;=\n]*=((['"]).*?\2|[^;\n]*)/);
            if (filenameMatch && filenameMatch[1]) {
                filename = decodeURIComponent(filenameMatch[1].replace(/['"]/g, ''));
            }
        }

        const url = window.URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = filename;
        link.style.display = 'none';
        document.body.appendChild(link);
        link.click();
        
        window.URL.revokeObjectURL(url);
        document.body.removeChild(link);

        ElMessage.success('导出成功');
    } catch (error) {
        console.error('导出失败:', error);
        ElMessage.error(error.message || '导出失败，请稍后重试');
    } finally {
        exporting.value = false;
    }
};
</script>

<style scoped></style>
