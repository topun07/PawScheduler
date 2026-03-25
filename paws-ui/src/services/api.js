import axios from "axios";

export const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || "http://localhost:8082",
});

export const Groomers = {
  list: () => api.get("/api/groomers").then(r => r.data),
  availability: (groomerId, date, minutes) =>
    api.get(`/api/groomers/${groomerId}/availability`, { params: { date, minutes } })
      .then(r => r.data),
};

export const Grooming = {
  quote: (payload) => api.post("/api/grooming/quote-duration", payload).then(r => r.data),
  schedule: (payload) => api.post("/api/grooming/schedule", payload).then(r => r.data),
};
