<template>
  <div class="shell">
    <aside class="sidebar glass-card">
      <div class="brand">
        <div class="brand-icon">U</div>
        <div>
          <div class="brand-title">无人机综合管控平台</div>
         
        </div>
      </div>
      <el-menu
        class="menu"
        router
        :default-active="route.path"
        background-color="transparent"
        text-color="#1f2937"
        active-text-color="#2563eb"
      >
        <el-menu-item index="/dashboard">总览看板</el-menu-item>
        <el-menu-item index="/drones">无人机管理</el-menu-item>
        <el-menu-item index="/tasks">飞行任务</el-menu-item>
        <el-menu-item index="/logs">飞行轨迹</el-menu-item>
        <el-menu-item index="/alerts">告警管理</el-menu-item>
      </el-menu>
      <div class="sidebar-footer">
        <el-button type="primary" plain @click="logout">退出登录</el-button>
      </div>
    </aside>

    <main class="content">
      <header class="topbar glass-card">
        <div>
          <div class="top-title">无人机综合管控平台</div>
         
        </div>
        <div class="user-box">
          <div class="user-name">{{ userName }}</div>
          <div class="user-role muted">{{ userRoleText }}</div>
        </div>
      </header>

      <section class="page-shell">
        <transition name="page-fade" mode="out-in">
          <router-view />
        </transition>
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { meApi } from "../api/auth";

const route = useRoute();
const router = useRouter();
const userName = ref("管理员");
const userRole = ref("admin");

const userRoleText = computed(() => (userRole.value === "admin" ? "管理员" : "操作员"));

async function loadUser() {
  const cached = localStorage.getItem("uav_user");
  if (cached) {
    const user = JSON.parse(cached);
    userName.value = user.username || "管理员";
    userRole.value = user.role || "admin";
  }
  try {
    const res: any = await meApi();
    const user = res.data;
    userName.value = user.username;
    userRole.value = user.role;
    localStorage.setItem("uav_user", JSON.stringify(user));
  } catch {
    // 保持缓存信息即可
  }
}

function logout() {
  localStorage.removeItem("uav_token");
  localStorage.removeItem("uav_user");
  router.push("/login");
}

onMounted(loadUser);
</script>

<style scoped>
.shell {
  display: grid;
  grid-template-columns: 280px 1fr;
  min-height: 100vh;
  gap: 20px;
  padding: 20px;
}

.sidebar {
  display: flex;
  flex-direction: column;
  padding: 20px;
  gap: 18px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 14px;
}

.brand-icon {
  width: 54px;
  height: 54px;
  display: grid;
  place-items: center;
  border-radius: 16px;
  color: white;
  font-size: 24px;
  font-weight: 800;
  background: linear-gradient(135deg, var(--primary) 0%, #60a5fa 100%);
  box-shadow: 0 18px 30px rgba(37, 99, 235, 0.3);
}

.brand-title {
  font-size: 18px;
  font-weight: 800;
}

.menu {
  border: 0;
}

.sidebar-footer {
  margin-top: auto;
}

.content {
  min-width: 0;
}

.topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 24px;
}

.top-title {
  font-size: 24px;
  font-weight: 800;
}

.user-box {
  text-align: right;
}

.user-name {
  font-weight: 700;
}

@media (max-width: 1024px) {
  .shell {
    grid-template-columns: 1fr;
  }
}
</style>
