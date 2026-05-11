<template>
  <div class="glass-card panel">
    <div class="toolbar">
      <div>
        <h3 class="section-title">飞行任务</h3>
        <div class="muted">可创建、编辑、查看任务轨迹和执行状态。</div>
      </div>
      <el-button type="primary" @click="openCreate">新增任务</el-button>
    </div>

    <el-table :data="rows" stripe style="width: 100%" v-loading="loading">
      <el-table-column prop="name" label="任务名称" min-width="160" />
      <el-table-column prop="droneId" label="绑定无人机" width="140">
        <template #default="{ row }">{{ droneLabel(row.droneId) }}</template>
      </el-table-column>
      <el-table-column prop="altitude" label="高度" width="100" />
      <el-table-column prop="status" label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="taskTagType(row.status)">{{ taskTagLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="startTime" label="开始时间" min-width="170">
        <template #default="{ row }">{{ formatTime(row.startTime) }}</template>
      </el-table-column>
      <el-table-column prop="endTime" label="结束时间" min-width="170">
        <template #default="{ row }">{{ formatTime(row.endTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑任务' : '新增任务'"
      width="700px"
      top="5vh"
      class="form-dialog"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
        <el-form-item label="任务名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入任务名称" />
        </el-form-item>
        <el-form-item label="绑定无人机" prop="droneId">
          <el-select v-model="form.droneId" placeholder="请选择无人机" clearable>
            <el-option v-for="drone in droneOptions" :key="drone.id" :label="`${drone.droneId} - ${drone.model}`" :value="drone.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="飞行高度" prop="altitude">
          <el-input v-model="form.altitude" placeholder="请输入飞行高度" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择状态">
            <el-option label="待执行" value="pending" />
            <el-option label="执行中" value="running" />
            <el-option label="已完成" value="completed" />
            <el-option label="已取消" value="cancelled" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker v-model="form.startTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" placeholder="请选择开始时间" />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker v-model="form.endTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" placeholder="请选择结束时间" />
        </el-form-item>
        <el-form-item label="航点信息" prop="waypointsText">
          <el-input
            v-model="form.waypointsText"
            :rows="5"
            type="textarea"
            placeholder="每行一个航点，格式：纬度,经度&#10;例如：30.27412,120.15507"
          />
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
import { ElMessageBox } from "element-plus";
import type { FormInstance, FormRules } from "element-plus";
import dayjs from "dayjs";
import { ElMessage } from "element-plus";
import { createTask, deleteTask, fetchTasks, updateTask } from "../api/tasks";
import { fetchDrones } from "../api/drones";

const loading = ref(false);
const saving = ref(false);
const rows = ref<any[]>([]);
const droneOptions = ref<any[]>([]);
const dialogVisible = ref(false);
const editingId = ref<number | null>(null);
const formRef = ref<FormInstance>();
const form = reactive({
  name: "",
  droneId: null as number | null,
  altitude: "",
  status: "pending",
  startTime: "",
  endTime: "",
  waypointsText: "",
});

const rules: FormRules = {
  name: [{ required: true, message: "请输入任务名称", trigger: "blur" }],
  altitude: [{ required: true, message: "请输入飞行高度", trigger: "blur" }],
  status: [{ required: true, message: "请选择状态", trigger: "change" }],
  startTime: [{ required: true, message: "请选择开始时间", trigger: "change" }],
  endTime: [{ required: true, message: "请选择结束时间", trigger: "change" }],
  waypointsText: [{ required: true, message: "请输入航点信息", trigger: "blur" }],
};

function resetForm() {
  form.name = "";
  form.droneId = null;
  form.altitude = "";
  form.status = "pending";
  form.startTime = "";
  form.endTime = "";
  form.waypointsText = "";
}

function openCreate() {
  editingId.value = null;
  resetForm();
  form.startTime = dayjs().add(10, "minute").format("YYYY-MM-DD HH:mm:ss");
  form.endTime = dayjs().add(40, "minute").format("YYYY-MM-DD HH:mm:ss");
  dialogVisible.value = true;
}

function openEdit(row: any) {
  editingId.value = row.id;
  form.name = row.name;
  form.droneId = row.droneId;
  form.altitude = String(row.altitude);
  form.status = row.status;
  form.startTime = dayjs(row.startTime).format("YYYY-MM-DD HH:mm:ss");
  form.endTime = dayjs(row.endTime).format("YYYY-MM-DD HH:mm:ss");
  try {
    const parsed = JSON.parse(row.waypointsJson || "[]");
    form.waypointsText = parsed.map((item: any) => `${item.lat},${item.lng}`).join("\n");
  } catch {
    form.waypointsText = "";
  }
  dialogVisible.value = true;
}

async function loadData() {
  loading.value = true;
  try {
    const [taskRes, droneRes]: any = await Promise.all([fetchTasks(), fetchDrones()]);
    rows.value = taskRes.data;
    droneOptions.value = droneRes.data;
  } finally {
    loading.value = false;
  }
}

function buildWaypointsJson(text: string) {
  const lines = text
    .split("\n")
    .map((line) => line.trim())
    .filter(Boolean);
  const waypoints = lines.map((line) => {
    const [lat, lng] = line.split(",").map((value) => Number(value.trim()));
    if (Number.isNaN(lat) || Number.isNaN(lng)) {
      throw new Error("航点格式错误");
    }
    return { lat, lng };
  });
  return JSON.stringify(waypoints);
}

async function save() {
  await formRef.value?.validate();
  saving.value = true;
  try {
    let waypointsJson = "";
    try {
      waypointsJson = buildWaypointsJson(form.waypointsText);
    } catch {
      ElMessage.error("航点信息格式错误，请检查每一行是否为“纬度,经度”。");
      return;
    }
    const payload = {
      name: form.name,
      droneId: form.droneId,
      waypointsJson,
      altitude: Number(form.altitude),
      startTime: form.startTime,
      endTime: form.endTime,
      status: form.status,
    };
    if (editingId.value) {
      await updateTask(editingId.value, payload);
    } else {
      await createTask(payload);
    }
    dialogVisible.value = false;
    await loadData();
  } finally {
    saving.value = false;
  }
}

async function remove(row: any) {
  try {
    await ElMessageBox.confirm(
      `确认删除任务「${row.name}」吗？删除后该任务及其关联信息将被移除。`,
      "删除任务",
      {
        confirmButtonText: "确认删除",
        cancelButtonText: "先保留",
        type: "warning",
      }
    );
    await deleteTask(row.id);
    await loadData();
  } catch {
    // 用户取消删除
  }
}

function formatTime(value: string) {
  return value ? dayjs(value).format("YYYY-MM-DD HH:mm:ss") : "-";
}

function droneLabel(id: number) {
  const drone = droneOptions.value.find((item) => item.id === id);
  return drone ? `${drone.droneId}` : "-";
}

function taskTagType(status: string) {
  return status === "running" ? "success" : status === "completed" ? "info" : status === "cancelled" ? "danger" : "warning";
}

function taskTagLabel(status: string) {
  return status === "running" ? "执行中" : status === "completed" ? "已完成" : status === "cancelled" ? "已取消" : "待执行";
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

@media (max-width: 960px) {
  .toolbar {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
