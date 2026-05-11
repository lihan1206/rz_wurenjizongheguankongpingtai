import http from "./http";

export function fetchDrones() {
  return http.get("/drones");
}

export function createDrone(data: any) {
  return http.post("/drones", data);
}

export function updateDrone(id: number, data: any) {
  return http.put(`/drones/${id}`, data);
}

export function deleteDrone(id: number) {
  return http.delete(`/drones/${id}`);
}
