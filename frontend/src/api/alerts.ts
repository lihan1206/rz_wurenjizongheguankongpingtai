import http from "./http";

export function fetchAlerts() {
  return http.get("/alerts");
}

export function markAlertRead(id: number) {
  return http.put(`/alerts/${id}/read`, { status: "read" });
}

export function deleteAlert(id: number) {
  return http.delete(`/alerts/${id}`);
}
