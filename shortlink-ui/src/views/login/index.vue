<script setup>
import { useLoginPage } from './index.js'

const {
    loading,
    isRegister,
    appTitle,
    footerText,
    form,
    handleLogin,
    handleRegister,
    toggleMode,
    User,
    Lock,
    Right,
    Postcard
} = useLoginPage()
</script>

<template>
    <div class="login-container">
        <div class="login-box glass">
            <div class="login-header">
                <div class="logo">
                    <img src="@/assets/logo.png" alt="logo" />
                </div>
                <div class="title">{{ appTitle }}</div>
                <div class="sub-title">
                    <p>{{ isRegister ? '用户注册' : '用户登录' }}</p>
                </div>
            </div>

            <div class="login-form">
                <div class="form-item">
                    <el-input v-model="form.username" placeholder="用户名" size="large" :prefix-icon="User" />
                </div>
                <div class="form-item">
                    <el-input v-model="form.password" type="password" placeholder="密码" size="large" :prefix-icon="Lock"
                        show-password />
                </div>

                <template v-if="isRegister">
                    <div class="form-item">
                        <el-input v-model="form.realName" placeholder="真实姓名/昵称" size="large" :prefix-icon="Postcard" />
                    </div>
                </template>

                <el-button type="primary" size="large" class="submit-btn" :loading="loading"
                    @click="isRegister ? handleRegister() : handleLogin()">
                    {{ isRegister ? '立即注册' : '进入系统' }}
                    <el-icon v-if="!loading" class="el-icon--right">
                        <Right />
                    </el-icon>
                </el-button>

                <div class="mode-switch">
                    <el-link type="primary" @click="toggleMode">
                        {{ isRegister ? '已有账号？去登录' : '没有账号？去注册' }}
                    </el-link>
                </div>
            </div>

            <div class="login-footer">{{ footerText }}</div>
        </div>
    </div>
</template>

<style scoped lang="scss" src="./index.scss"></style>
