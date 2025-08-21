import axios from "axios";

// 创建 axios 实例
const api = axios.create({
  baseURL: "http://127.0.0.1:8080",
  timeout: 5000,
  headers: {
    "Content-Type": "application/json",
  },
});

// 封装 POST 方法
export function post(url, entity) {
  return api.post(url, entity);
}
//封装GET方法
export function get(url, params) {
  return api.get(url, { params });
}
//封装删除方法
export function del(url, params) {
  return api.delete(url, { params });
}
export default {
  post,
  get,
  del,
};
