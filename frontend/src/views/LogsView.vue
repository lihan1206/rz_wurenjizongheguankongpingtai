<template>
  <div class="glass-card panel">
    <div class="toolbar">
      <div>
        <h3 class="section-title">飞行轨迹</h3>
        <div class="muted">展示任务轨迹记录，并支持新增记录。</div>
      </div>
      <div class="toolbar-actions">
        <el-select v-model="taskFilter" placeholder="按任务筛选" clearable style="width: 220px" @change="loadData">
          <el-option v-for="task in tasks" :key="task.id" :label="task.name" :value="task.id" />
        </el-select>
        <el-button type="primary" @click="openCreate">新增轨迹点</el-button>
      </div>
    </div>

    <el-table :data="rows" stripe style="width: 100%" v-loading="loading">
      <el-table-column prop="taskId" label="任务" width="180">
        <template #default="{ row }">{{ taskLabel(row.taskId) }}</template>
      </el-table-column>
      <el-table-column prop="lat" label="纬度" width="140" />
      <el-table-column prop="lng" label="经度" width="140" />
      <el-table-column prop="altitude" label="高度" width="100" />
      <el-table-column prop="timestamp" label="时间" min-width="170">
        <template #default="{ row }">{{ formatTime(row.timestamp) }}</template>
      </el-table-column>
    </el-table>

    <el-dialog
      v-model="dialogVisible"
      title="新增轨迹点"
      width="520px"
      top="5vh"
      class="form-dialog"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
        <el-form-item label="任务" prop="taskId">
          <el-select v-model="form.taskId" placeholder="请选择任务">
            <el-option v-for="task in tasks" :key="task.id" :label="task.name" :value="task.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="纬度" prop="lat">
          <el-input v-model="form.lat" placeholder="请输入纬度" />
        </el-form-item>
        <el-form-item label="经度" prop="lng">
          <el-input v-model="form.lng" placeholder="请输入经度" />
        </el-form-item>
        <el-form-item label="高度" prop="altitude">
          <el-input v-model="form.altitude" placeholder="请输入高度" />
        </el-form-item>
        <el-form-item label="时间">
          <el-date-picker v-model="form.timestamp" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" placeholder="默认当前时间" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from "vue";
import type { FormInstance, FormRules } from "element-plus";
import dayjs from "dayjs";
import { createLog, fetchLogs } from "../api/logs";
import { fetchTasks } from "../api/tasks";

const loading = ref(false);
const saving = ref(false);
const rows = ref<any[]>([]);
const tasks = ref<any[]>([]);
const taskFilter = ref<number | null>(null);
const dialogVisible = ref(false);
const formRef = ref<FormInstance>();
const form = reactive({
  taskId: null as number | null,
  lat: "",
  lng: "",
  altitude: "",
  timestamp: "",
});

const rules: FormRules = {
  taskId: [{ required: true, message: "请选择任务", trigger: "change" }],
  lat: [{ required: true, message: "请输入纬度", trigger: "blur" }],
  lng: [{ required: true, message: "请输入经度", trigger: "blur" }],
  altitude: [{ required: true, message: "请输入高度", trigger: "blur" }],
};

function resetForm() {
  form.taskId = taskFilter.value;
  form.lat = "";
  form.lng = "";
  form.altitude = "";
  form.timestamp = dayjs().format("YYYY-MM-DD HH:mm:ss");
}

function openCreate() {
  resetForm();
  dialogVisible.value = true;
}

async function loadData() {
  loading.value = true;
  try {
    const [logRes, taskRes]: any = await Promise.all([fetchLogs(taskFilter.value), fetchTasks()]);
    rows.value = logRes.data;
    tasks.value = taskRes.data;
  } finally {
    loading.value = false;
  }
}

async function save() {
  await formRef.value?.validate();
  saving.value = true;
  try {
    await createLog({
      taskId: form.taskId,
      lat: Number(form.lat),
      lng: Number(form.lng),
      altitude: Number(form.altitude),
      timestamp: form.timestamp,
    });
    dialogVisible.value = false;
    await loadData();
  } finally {
    saving.value = false;
  }
}

function taskLabel(id: number) {
  const task = tasks.value.find((item) => item.id === id);
  return task ? task.name : `任务 #${id}`;
}

function formatTime(value: string) {
  return value ? dayjs(value).format("YYYY-MM-DD HH:mm:ss") : "-";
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

.toolbar-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

@media (max-width: 960px) {
  .toolbar {
    flex-direction: column;
    align-items: flex-start;
  }

  .toolbar-actions {
    width: 100%;
    flex-wrap: wrap;
  }
}
</style>
