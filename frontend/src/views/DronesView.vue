<template>
  <div class="glass-card panel">
    <div class="toolbar">
      <div>
        <h3 class="section-title">无人机管理</h3>
        <div class="muted">维护无人机编号、型号、位置和电量。</div>
      </div>
      <div class="toolbar-actions">
        <el-input v-model="keyword" placeholder="搜索编号或型号" clearable style="width: 240px" />
        <el-button type="primary" @click="openCreate">新增无人机</el-button>
      </div>
    </div>

    <el-table :data="filteredRows" stripe style="width: 100%" v-loading="loading">
      <el-table-column prop="droneId" label="编号" width="140" />
      <el-table-column prop="model" label="型号" min-width="160" />
      <el-table-column prop="status" label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)">{{ statusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="locationLat" label="纬度" width="140" />
      <el-table-column prop="locationLng" label="经度" width="140" />
      <el-table-column prop="battery" label="电量%" width="100" />
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑无人机' : '新增无人机'"
      width="520px"
      top="5vh"
      class="form-dialog"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
        <el-form-item label="无人机编号" prop="droneId">
          <el-input v-model="form.droneId" placeholder="请输入无人机编号" />
        </el-form-item>
        <el-form-item label="型号" prop="model">
          <el-input v-model="form.model" placeholder="请输入型号" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择状态">
            <el-option label="在线" value="online" />
            <el-option label="离线" value="offline" />
            <el-option label="维修中" value="maintenance" />
          </el-select>
        </el-form-item>
        <el-form-item label="纬度" prop="locationLat">
          <el-input v-model="form.locationLat" placeholder="请输入纬度" />
        </el-form-item>
        <el-form-item label="经度" prop="locationLng">
          <el-input v-model="form.locationLng" placeholder="请输入经度" />
        </el-form-item>
        <el-form-item label="电量%" prop="battery">
          <el-input v-model="form.battery" placeholder="请输入电量" />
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
import { computed, onMounted, reactive, ref } from "vue";
import type { FormInstance, FormRules } from "element-plus";
import { ElMessageBox } from "element-plus";
import { createDrone, deleteDrone, fetchDrones, updateDrone } from "../api/drones";

const loading = ref(false);
const saving = ref(false);
const rows = ref<any[]>([]);
const keyword = ref("");
const dialogVisible = ref(false);
const editingId = ref<number | null>(null);
const formRef = ref<FormInstance>();
const form = reactive({
  droneId: "",
  model: "",
  status: "online",
  locationLat: "",
  locationLng: "",
  battery: 100,
});

const rules: FormRules = {
  droneId: [{ required: true, message: "请输入无人机编号", trigger: "blur" }],
  model: [{ required: true, message: "请输入型号", trigger: "blur" }],
  status: [{ required: true, message: "请选择状态", trigger: "change" }],
  locationLat: [{ required: true, message: "请输入纬度", trigger: "blur" }],
  locationLng: [{ required: true, message: "请输入经度", trigger: "blur" }],
  battery: [{ required: true, message: "请输入电量", trigger: "blur" }],
};

const filteredRows = computed(() =>
  rows.value.filter((item) =>
    `${item.droneId}${item.model}`.toLowerCase().includes(keyword.value.toLowerCase())
  )
);

function resetForm() {
  form.droneId = "";
  form.model = "";
  form.status = "online";
  form.locationLat = "";
  form.locationLng = "";
  form.battery = 100;
}

function openCreate() {
  editingId.value = null;
  resetForm();
  dialogVisible.value = true;
}

function openEdit(row: any) {
  editingId.value = row.id;
  form.droneId = row.droneId;
  form.model = row.model;
  form.status = row.status;
  form.locationLat = String(row.locationLat);
  form.locationLng = String(row.locationLng);
  form.battery = row.battery;
  dialogVisible.value = true;
}

async function loadData() {
  loading.value = true;
  try {
    const res: any = await fetchDrones();
    rows.value = res.data;
  } finally {
    loading.value = false;
  }
}

async function save() {
  await formRef.value?.validate();
  saving.value = true;
  try {
    const payload = {
      ...form,
      locationLat: Number(form.locationLat),
      locationLng: Number(form.locationLng),
      battery: Number(form.battery),
    };
    if (editingId.value) {
      await updateDrone(editingId.value, payload);
    } else {
      await createDrone(payload);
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
      `确认删除无人机「${row.droneId}」吗？删除后该记录将永久移除。`,
      "删除无人机",
      {
        confirmButtonText: "确认删除",
        cancelButtonText: "先保留",
        type: "warning",
      }
    );
    await deleteDrone(row.id);
    await loadData();
  } catch {
    // 用户取消删除
  }
}

function statusLabel(status: string) {
  return status === "online" ? "在线" : status === "offline" ? "离线" : "维修中";
}

function statusType(status: string) {
  return status === "online" ? "success" : status === "offline" ? "info" : "warning";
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
  align-items: center;
  gap: 12px;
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
