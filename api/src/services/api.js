import axios from "axios";
const api = axios.create({ baseURL: "http://localhost:8082" }); // match your port
export default api;
