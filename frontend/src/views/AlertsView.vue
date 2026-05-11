<template>
  <div class="glass-card panel">
    <div class="toolbar">
      <div>
        <h3 class="section-title">告警管理</h3>
        <div class="muted">支持标记已读与删除，删除前会弹出 UI 确认弹窗。</div>
      </div>
      <el-button @click="loadData">刷新</el-button>
    </div>

    <el-table :data="rows" stripe style="width: 100%" v-loading="loading">
      <el-table-column prop="droneId" label="无人机" width="140">
        <template #default="{ row }">{{ droneLabel(row.droneId) }}</template>
      </el-table-column>
      <el-table-column prop="type" label="类型" width="130">
        <template #default="{ row }">
          <el-tag :type="row.type === 'low_battery' ? 'warning' : 'danger'">
            {{ row.type === 'low_battery' ? '低电量' : '信号丢失' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="message" label="告警内容" min-width="280" />
      <el-table-column prop="timestamp" label="时间" min-width="170">
        <template #default="{ row }">{{ formatTime(row.timestamp) }}</template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="row.status === 'read' ? 'success' : 'danger'">
            {{ row.status === 'read' ? '已读' : '未读' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" :disabled="row.status === 'read'" @click="markRead(row)">标记已读</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import dayjs from "dayjs";
import { ElMessageBox } from "element-plus";
import { deleteAlert, fetchAlerts, markAlertRead } from "../api/alerts";
import { fetchDrones } from "../api/drones";

const loading = ref(false);
const rows = ref<any[]>([]);
const drones = ref<any[]>([]);

async function loadData() {
  loading.value = true;
  try {
    const [alertRes, droneRes]: any = await Promise.all([fetchAlerts(), fetchDrones()]);
    rows.value = alertRes.data;
    drones.value = droneRes.data;
  } finally {
    loading.value = false;
  }
}

function droneLabel(id: number) {
  const drone = drones.value.find((item) => item.id === id);
  return drone ? drone.droneId : `无人机 #${id}`;
}

function formatTime(value: string) {
  return value ? dayjs(value).format("YYYY-MM-DD HH:mm:ss") : "-";
}

async function markRead(row: any) {
  await markAlertRead(row.id);
  await loadData();
}

async function remove(row: any) {
  try {
    await ElMessageBox.confirm(
      `确认删除告警记录吗？该操作会永久移除这条告警。`,
      "删除告警",
      {
        confirmButtonText: "确认删除",
        cancelButtonText: "先保留",
        type: "warning",
      }
    );
    await deleteAlert(row.id);
    await loadData();
  } catch {
    // 用户取消删除
  }
}

onMounted(loadData);
</script>

<style scoped>
.panel {
  padding: 22px;
}

.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
}
</style>
