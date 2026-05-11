import { createRouter, createWebHistory } from "vue-router";
import LoginView from "../views/LoginView.vue";
import MainLayout from "../layouts/MainLayout.vue";
import DashboardView from "../views/DashboardView.vue";
import DronesView from "../views/DronesView.vue";
import TasksView from "../views/TasksView.vue";
import LogsView from "../views/LogsView.vue";
import AlertsView from "../views/AlertsView.vue";

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: "/login", component: LoginView, meta: { public: true } },
    {
      path: "/",
      component: MainLayout,
      children: [
        { path: "", redirect: "/dashboard" },
        { path: "dashboard", component: DashboardView },
        { path: "drones", component: DronesView },
        { path: "tasks", component: TasksView },
        { path: "logs", component: LogsView },
        { path: "alerts", component: AlertsView },
      ],
    },
  ],
});

router.beforeEach((to) => {
  const token = localStorage.getItem("uav_token");
  if (!to.meta.public && !token) {
    return "/login";
  }
  if (to.path === "/login" && token) {
    return "/dashboard";
  }
  return true;
});

export default router;
