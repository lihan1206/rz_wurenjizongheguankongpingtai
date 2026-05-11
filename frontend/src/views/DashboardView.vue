<template>
  <div class="dashboard">
    <section class="hero glass-card">
      <div>
        <div class="hero-tag">实时总览</div>
        <h2>平台运行状态</h2>
        <p class="muted">以下统计来自后端真实数据库，刷新即读最新数据。</p>
      </div>
      <el-button :loading="loading" type="primary" @click="loadData">刷新数据</el-button>
    </section>

    <section class="cards">
      <div v-for="card in statCards" :key="card.label" class="stat glass-card">
        <span class="label">{{ card.label }}</span>
        <strong>{{ card.value }}</strong>
        <span class="muted">{{ card.tip }}</span>
      </div>
    </section>

    <section class="grid-two">
      <div class="glass-card panel">
        <h3 class="section-title">无人机状态</h3>
        <el-skeleton v-if="loading" :rows="4" animated />
        <el-space v-else direction="vertical" fill>
          <div v-for="item in droneStatus" :key="item.label" class="status-row">
            <span>{{ item.label }}</span>
            <el-progress :percentage="item.percentage" :status="item.percentage < 30 ? 'exception' : 'success'" />
          </div>
        </el-space>
      </div>

      <div class="glass-card panel">
        <h3 class="section-title">最新告警</h3>
        <el-skeleton v-if="loading" :rows="4" animated />
        <el-empty v-else-if="recentAlerts.length === 0" description="暂无告警" />
        <el-timeline v-else>
          <el-timeline-item
            v-for="item in recentAlerts"
            :key="item.id"
            :timestamp="item.timestamp"
            placement="top"
          >
            <div class="alert-title">{{ item.message }}</div>
            <div class="muted">状态：{{ item.status === 'read' ? '已读' : '未读' }}</div>
          </el-timeline-item>
        </el-timeline>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { fetchSummary } from "../api/dashboard";

const loading = ref(false);
const summary = ref<any>(null);

const statCards = computed(() => [
  { label: "无人机总数", value: summary.value?.droneCount ?? 0, tip: "平台内注册设备总量" },
  { label: "在线无人机", value: summary.value?.onlineDroneCount ?? 0, tip: "当前处于在线状态" },
  { label: "任务总数", value: summary.value?.taskCount ?? 0, tip: "包含执行中与已完成任务" },
  { label: "未读告警", value: summary.value?.unreadAlertCount ?? 0, tip: "需要尽快处理的异常" },
]);

const droneStatus = computed(() => [
  { label: "在线", percentage: summary.value ? Math.round((summary.value.onlineDroneCount / Math.max(summary.value.droneCount, 1)) * 100) : 0 },
  { label: "执行中任务", percentage: summary.value ? Math.round((summary.value.runningTaskCount / Math.max(summary.value.taskCount, 1)) * 100) : 0 },
  { label: "轨迹记录完成度", percentage: summary.value ? Math.min(100, Math.round((summary.value.logCount / 10) * 10)) : 0 },
]);

const recentAlerts = computed(() => summary.value?.recentAlerts ?? []);

async function loadData() {
  loading.value = true;
  try {
    const res: any = await fetchSummary();
    summary.value = res.data;
  } finally {
    loading.value = false;
  }
}

onMounted(loadData);
</script>

<style scoped>
.dashboard {
  display: grid;
  gap: 18px;
}

.hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24px;
}

.hero-tag {
  display: inline-flex;
  padding: 6px 12px;
  border-radius: 999px;
  background: rgba(37, 99, 235, 0.12);
  color: var(--primary-deep);
  font-weight: 700;
  margin-bottom: 8px;
}

.hero h2 {
  margin: 0;
  font-size: 28px;
}

.cards {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}

.stat {
  padding: 20px;
}

.stat .label {
  color: var(--muted);
  font-size: 14px;
}

.stat strong {
  display: block;
  margin: 10px 0;
  font-size: 34px;
}

.grid-two {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.panel {
  padding: 22px;
}

.status-row {
  display: grid;
  gap: 8px;
}

.alert-title {
  font-weight: 700;
  margin-bottom: 4px;
}

@media (max-width: 1100px) {
  .cards,
  .grid-two {
    grid-template-columns: 1fr;
  }

  .hero {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
}
</style>
