<script setup>
import { useProfilePage } from './index.js'
import { useResponsive } from '@/composables/useResponsive'

const { isMobile } = useResponsive()
const {
  loading,
  pageLoading,
  passwordDialogVisible,
  passwordForm,
  basicForm,
  extraInfo,
  accountInfo,
  handleUpdate,
  openPasswordDialog,
  handleUpdatePassword,
  User,
  Postcard,
  Iphone,
  Message,
  CreditCard,
  OfficeBuilding,
  Location,
  Calendar,
  Lock
} = useProfilePage()
</script>

<template>
  <div class="dashboard">
    <el-skeleton :loading="pageLoading" animated>
      <template #template>
        <div class="dashboard-content">
          <div class="stats-row">
            <div class="stat-card glass"><el-skeleton-item variant="h1" style="width: 100%" /></div>
            <div class="stat-card glass"><el-skeleton-item variant="h1" style="width: 100%" /></div>
            <div class="stat-card glass"><el-skeleton-item variant="h1" style="width: 100%" /></div>
            <div class="stat-card glass"><el-skeleton-item variant="h1" style="width: 100%" /></div>
          </div>
          <div class="content-row">
            <div class="panel-card glass">
              <el-skeleton-item variant="text" style="width: 40%" />
              <el-skeleton-item variant="p" style="margin-top: 14px" />
              <el-skeleton-item variant="p" />
              <el-skeleton-item variant="p" />
            </div>
            <div class="panel-card glass">
              <el-skeleton-item variant="text" style="width: 60%" />
              <el-skeleton-item variant="p" style="margin-top: 14px" />
              <el-skeleton-item variant="p" />
              <el-skeleton-item variant="p" />
            </div>
          </div>
        </div>
      </template>

      <template #default>
        <div class="dashboard-content">
          <div class="stats-row">
            <div class="stat-card glass">
              <div class="stat-icon-wrapper blue">
                <el-icon><User /></el-icon>
              </div>
              <div class="stat-details">
                <div class="stat-label">用户名</div>
                <div class="stat-value">{{ basicForm.username || '-' }}</div>
              </div>
            </div>
            <div class="stat-card glass">
              <div class="stat-icon-wrapper purple">
                <el-icon><Postcard /></el-icon>
              </div>
              <div class="stat-details">
                <div class="stat-label">真实姓名/昵称</div>
                <div class="stat-value">{{ basicForm.realName || '-' }}</div>
              </div>
            </div>
            <div class="stat-card glass">
              <div class="stat-icon-wrapper green">
                <el-icon><OfficeBuilding /></el-icon>
              </div>
              <div class="stat-details">
                <div class="stat-label">账号状态</div>
                <div class="stat-value">{{ accountInfo.statusText }}</div>
              </div>
            </div>
            <div class="stat-card glass">
              <div class="stat-icon-wrapper orange">
                <el-icon><Calendar /></el-icon>
              </div>
              <div class="stat-details">
                <div class="stat-label">注册时间</div>
                <div class="stat-value">{{ accountInfo.registerTime }}</div>
              </div>
            </div>
          </div>

          <div class="content-row">
            <div class="panel-card glass">
              <div class="panel-header">
                <span>基础信息</span>
                <el-button :icon="Lock" plain @click="openPasswordDialog">修改密码</el-button>
              </div>
              <el-form :model="basicForm" label-width="120px" class="profile-form">
                <el-form-item label="用户名">
                  <el-input v-model="basicForm.username" disabled :prefix-icon="User" />
                </el-form-item>
                <el-form-item label="真实姓名/昵称">
                  <el-input v-model="basicForm.realName" :prefix-icon="Postcard" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" :loading="loading" @click="handleUpdate">保存修改</el-button>
                </el-form-item>
              </el-form>
            </div>

            <div class="panel-card glass">
              <div class="panel-header">
                <span>扩展信息（暂不支持编辑）</span>
              </div>
              <el-form :model="extraInfo" label-width="120px" class="profile-form">
                <el-form-item label="手机号">
                  <el-input v-model="extraInfo.phone" disabled :prefix-icon="Iphone" />
                </el-form-item>
                <el-form-item label="邮箱">
                  <el-input v-model="extraInfo.mail" disabled :prefix-icon="Message" />
                </el-form-item>
                <el-form-item label="身份证号">
                  <el-input v-model="extraInfo.idCard" disabled :prefix-icon="CreditCard" />
                </el-form-item>
                <el-form-item label="常住地址">
                  <el-input v-model="extraInfo.address" disabled :prefix-icon="Location" />
                </el-form-item>
              </el-form>
            </div>
          </div>

          <div class="content-row single">
            <div class="panel-card glass">
              <div class="panel-header">
                <span>登录信息</span>
              </div>
              <div class="info-grid">
                <div class="info-item">
                  <div class="info-label">最近登录时间</div>
                  <div class="info-value">{{ accountInfo.lastLoginTime }}</div>
                </div>
                <div class="info-item">
                  <div class="info-label">最近登录 IP</div>
                  <div class="info-value">{{ accountInfo.lastLoginIp }}</div>
                </div>
                <div class="info-item">
                  <div class="info-label">生日</div>
                  <div class="info-value">{{ extraInfo.birthday }}</div>
                </div>
                <div class="info-item">
                  <div class="info-label">公司</div>
                  <div class="info-value">{{ extraInfo.company }}</div>
                </div>
                <div class="info-item">
                  <div class="info-label">职位</div>
                  <div class="info-value">{{ extraInfo.position }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </template>
    </el-skeleton>

    <el-dialog v-model="passwordDialogVisible" title="修改密码" :width="isMobile ? '95%' : '420px'">
      <el-form :model="passwordForm" :label-width="isMobile ? '90px' : '110px'">
        <el-form-item label="旧密码">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password autocomplete="off" />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="passwordForm.newPassword" type="password" show-password autocomplete="off" />
        </el-form-item>
        <el-form-item label="确认新密码">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password autocomplete="off" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="loading" @click="handleUpdatePassword">确认修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss" src="./index.scss"></style>
