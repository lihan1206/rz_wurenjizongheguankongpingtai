import http from "./http";

export function fetchLogs(taskId?: number | null) {
  return http.get("/logs", { params: taskId ? { taskId } : {} });
}

export function createLog(data: any) {
  return http.post("/logs", data);
}
