<template>
  <div class="login-wrap">
    <div class="login-hero">
      <div class="hero-chip">无人机综合管控平台</div>
      <h1>把飞行、告警和轨迹管理放进一个清晰的控制台</h1>
    
      <div class="hero-stats">
        <div class="stat-card">
          <strong>01</strong>
          <span>真实数据接入</span>
        </div>
        <div class="stat-card">
          <strong>02</strong>
          <span>容器一键启动</span>
        </div>
        <div class="stat-card">
          <strong>03</strong>
          <span>中文界面全覆盖</span>
        </div>
      </div>
    </div>

    <div class="login-panel glass-card">
      <h2>登录系统</h2>
      <p class="muted">请输入测试账号进入平台。</p>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @keyup.enter="submit">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" size="large" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" placeholder="请输入密码" show-password size="large" />
        </el-form-item>
        <el-button :loading="loading" type="primary" size="large" class="login-btn" @click="submit">
          进入平台
        </el-button>
      </el-form>
     
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from "vue";
import { useRouter } from "vue-router";
import type { FormInstance, FormRules } from "element-plus";
import { ElMessage } from "element-plus";
import { loginApi } from "../api/auth";

const router = useRouter();
const loading = ref(false);
const formRef = ref<FormInstance>();
const form = reactive({
  username: "admin",
  password: "123456",
});

const rules: FormRules = {
  username: [{ required: true, message: "请输入用户名", trigger: "blur" }],
  password: [{ required: true, message: "请输入密码", trigger: "blur" }],
};

async function submit() {
  await formRef.value?.validate();
  loading.value = true;
  try {
    const res: any = await loginApi(form);
    localStorage.setItem("uav_token", res.data.token);
    localStorage.setItem("uav_user", JSON.stringify(res.data.user));
    ElMessage.success("登录成功");
    router.push("/dashboard");
  } finally {
    loading.value = false;
  }
}
</script>

<style scoped>
.login-wrap {
  min-height: 100vh;
  display: grid;
  grid-template-columns: 1.3fr 0.8fr;
  gap: 24px;
  align-items: center;
  padding: 36px;
  background:
    radial-gradient(circle at 15% 20%, rgba(37, 99, 235, 0.28), transparent 30%),
    radial-gradient(circle at 85% 12%, rgba(96, 165, 250, 0.28), transparent 24%),
    linear-gradient(135deg, #eef4ff 0%, #f8fbff 100%);
}

.login-hero {
  padding: 48px;
  color: #10213a;
}

.hero-chip {
  display: inline-flex;
  padding: 8px 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.7);
  border: 1px solid rgba(255, 255, 255, 0.8);
  box-shadow: 0 12px 30px rgba(15, 23, 42, 0.08);
  margin-bottom: 18px;
  font-weight: 700;
}

h1 {
  font-size: clamp(36px, 4vw, 58px);
  line-height: 1.08;
  margin: 0 0 18px;
  max-width: 10ch;
}

p {
  max-width: 56ch;
  font-size: 16px;
  line-height: 1.9;
}

.hero-stats {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
  max-width: 700px;
  margin-top: 28px;
}

.stat-card {
  padding: 18px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.64);
  border: 1px solid rgba(255, 255, 255, 0.8);
  box-shadow: 0 18px 30px rgba(15, 23, 42, 0.08);
  display: grid;
  gap: 6px;
}

.stat-card strong {
  font-size: 28px;
  color: var(--primary);
}

.login-panel {
  padding: 36px;
}

.login-panel h2 {
  margin: 0 0 8px;
  font-size: 28px;
}

.login-btn {
  width: 100%;
  margin-top: 8px;
}

.tips {
  margin-top: 20px;
}

@media (max-width: 960px) {
  .login-wrap {
    grid-template-columns: 1fr;
    padding: 18px;
  }

  .login-hero {
    padding: 18px;
  }

  .hero-stats {
    grid-template-columns: 1fr;
  }
}
</style>
