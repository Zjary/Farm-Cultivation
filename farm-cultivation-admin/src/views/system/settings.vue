<template>
  <div class="card-container">
    <el-card shadow="never" header="系统全局配置">
      <el-form :model="settingsForm" label-width="150px" style="max-width: 600px">
        <el-form-item label="系统名称">
          <el-input v-model="settingsForm.systemName" placeholder="请输入系统名称" />
        </el-form-item>
        <el-form-item label="Logo URL">
          <el-input v-model="settingsForm.logoUrl" placeholder="请输入 Logo 地址" />
        </el-form-item>
        <el-form-item label="版权信息">
          <el-input v-model="settingsForm.copyright" placeholder="请输入版权声明" />
        </el-form-item>
        <el-form-item label="登录验证码">
          <el-switch v-model="settingsForm.captchaEnabled" active-text="开启" inactive-text="关闭" />
        </el-form-item>
        <el-form-item label="注册功能">
          <el-switch v-model="settingsForm.registerEnabled" active-text="开启" inactive-text="关闭" />
        </el-form-item>
        <el-form-item label="JWT 过期时间 (分钟)">
          <el-input-number v-model="settingsForm.tokenExpire" :min="30" :max="1440" />
        </el-form-item>
        <el-form-item label="MinIO 地址">
          <el-input v-model="settingsForm.minioUrl" placeholder="http://localhost:9000" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSave">保存修改</el-button>
          <el-button @click="resetForm">重置配置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { reactive } from 'vue'
import { ElMessage } from 'element-plus'

const settingsForm = reactive({
  systemName: '基于Spring Cloud的农场耕种作业管理系统',
  logoUrl: '/vite.svg',
  copyright: 'Copyright © 2026 基于Spring Cloud的农场耕种作业管理系统. All Rights Reserved.',
  captchaEnabled: true,
  registerEnabled: false,
  tokenExpire: 720,
  minioUrl: 'http://localhost:9000'
})

const handleSave = () => {
  ElMessage.success('系统配置已更新')
}

const resetForm = () => {
  Object.assign(settingsForm, {
    systemName: '基于Spring Cloud的农场耕种作业管理系统',
    logoUrl: '/vite.svg',
    copyright: 'Copyright © 2026 基于Spring Cloud的农场耕种作业管理系统. All Rights Reserved.',
    captchaEnabled: true,
    registerEnabled: false,
    tokenExpire: 720,
    minioUrl: 'http://localhost:9000'
  })
  ElMessage.info('已恢复默认配置')
}
</script>
