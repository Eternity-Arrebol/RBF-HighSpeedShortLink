<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

const goDashboard = () => {
    router.replace('/dashboard')
}

</script>

<template>
    <div class="notfound">
        <el-result icon="warning" title="404" sub-title="页面不存在">
            <template #extra>
                <el-space>
                    <el-button type="primary" @click="goDashboard">返回仪表盘</el-button>
                </el-space>
            </template>
        </el-result>
    </div>
</template>

<style scoped lang="scss">
.notfound {
    height: 100%;
    background: #fff;
    border-radius: 24px;
    display: flex;
    align-items: center;
    justify-content: center;
}
</style>
