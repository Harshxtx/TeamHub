import axios from "axios";

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || "http://localhost:8080",
  headers: {
    "Content-Type": "application/json",
  },
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem("teamhub_token");
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401 && !error.config?.url?.includes("/auth/login")) {
      localStorage.removeItem("teamhub_token");
      localStorage.removeItem("teamhub_user");
      if (window.location.pathname !== "/login") {
        window.location.href = "/login";
      }
    }
    return Promise.reject(error);
  }
);

export const authApi = {
  login: (data) => api.post("/auth/login", data),
};

export const userApi = {
  register: (data) => api.post("/users", data),
  getAll: () => api.get("/users"),
  getById: (id) => api.get(`/users/${id}`),
  update: (id, data) => api.put(`/users/${id}`, data),
  recommendations: (id) => api.get(`/users/${id}/recommended-teams`),
};

export const skillApi = {
  getAll: () => api.get("/skills"),
  create: (data) => api.post("/skills", data),
};

export const teamApi = {
  getAll: () => api.get("/teams"),
  getMine: () => api.get("/my-team"),
  getById: (id) => api.get(`/teams/${id}`),
  create: (data) => api.post("/teams", data),
  update: (id, data) => api.put(`/teams/${id}`, data),
  delete: (id) => api.delete(`/teams/${id}`),
  members: (id) => api.get(`/teams/${id}/members`),
  removeMember: (teamId, userId) => api.delete(`/teams/${teamId}/members/${userId}`),
  leave: (teamId) => api.delete(`/teams/${teamId}/leave`),
};

export const requirementApi = {
  getByTeam: (teamId) => api.get(`/teams/${teamId}/requirements`),
  create: (data) => api.post("/team-requirements", data),
  update: (id, data) => api.put(`/team-requirements/${id}`, data),
  delete: (id) => api.delete(`/team-requirements/${id}`),
};

export const adminApi = {
  getUsers: () => api.get("/admin/users"),
  updateUser: (id, data) => api.put(`/admin/users/${id}`, data),
  deleteUser: (id) => api.delete(`/admin/users/${id}`),
  getTeams: () => api.get("/admin/teams"),
  updateTeam: (id, data) => api.put(`/admin/teams/${id}`, data),
  deleteTeam: (id) => api.delete(`/admin/teams/${id}`),
};

export const joinRequestApi = {
  create: (data) => api.post("/join-requests", data),
  getMine: () => api.get("/join-requests/my"),
  getForTeam: (teamId) => api.get(`/teams/${teamId}/join-requests`),
  accept: (id) => api.put(`/join-requests/${id}/accept`),
  reject: (id) => api.put(`/join-requests/${id}/reject`),
  remove: (id) => api.delete(`/join-requests/${id}`),
};

export default api;