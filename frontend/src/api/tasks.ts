import http from "./http";

export function fetchTasks() {
  return http.get("/tasks");
}

export function createTask(data: any) {
  return http.post("/tasks", data);
}

export function updateTask(id: number, data: any) {
  return http.put(`/tasks/${id}`, data);
}

export function deleteTask(id: number) {
  return http.delete(`/tasks/${id}`);
}
