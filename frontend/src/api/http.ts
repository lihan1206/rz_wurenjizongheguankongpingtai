import axios from "axios";
import { ElMessage } from "element-plus";

const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || "/api",
  timeout: 15000,
});

http.interceptors.request.use((config) => {
  const token = localStorage.getItem("uav_token");
  if (token && config.headers) {
    (config.headers as any).Authorization = `Bearer ${token}`;
  }
  return config;
});

http.interceptors.response.use(
  (response) => {
    const payload = response.data;
    if (payload && typeof payload.code === "number" && payload.code !== 0) {
      ElMessage.error(payload.message || "请求失败");
      return Promise.reject(new Error(payload.message || "请求失败"));
    }
    return payload;
  },
  (error) => {
    const message = error?.response?.data?.message || error?.message || "网络请求失败";
    if (error?.response?.status === 401) {
      localStorage.removeItem("uav_token");
      localStorage.removeItem("uav_user");
      window.location.href = "/login";
    }
    ElMessage.error(message);
    return Promise.reject(error);
  }
);

export default http;
