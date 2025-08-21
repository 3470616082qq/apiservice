<template>
  <div class="main">
    <!-- 左侧侧边栏 -->
    <div class="sidebar">
      <div class="sidebar-header">
        <h1>API文档管理</h1>
        <button @click="createGroup" class="primary-btn">
          <i class="fas fa-folder-plus"></i> 创建分组
        </button>
      </div>

      <div class="groups-list">
        <div class="apibox" v-for="(item, index) in grouplist" :key="item.id">
          <div class="group-header">
            <div class="group-title" @click="toggleGroup(index)">
              {{ item.groupName }}
              <span class="expand-icon">{{ item.expanded ? "−" : "+" }}</span>
            </div>
            <div class="group-actions">
              <button
                class="action-btn delete-group"
                @click.stop="deleteGroup(item.id, index)"
                title="删除分组"
              >
                <i class="fas fa-trash"></i>
              </button>
            </div>
          </div>

          <!-- 展开 API 列表及操作按钮 -->
          <div v-show="item.expanded" class="api-list">
            <button class="add-api-btn" @click="showAddApiForm(item.id, index)">
              <i class="fas fa-plus"></i> 添加API
            </button>
            <div
              class="api-item"
              v-for="(api, apiIndex) in item.list"
              :key="api.id"
              @click="selectApi(api)"
              :class="{ selected: selectedApi?.id === api.id }"
            >
              <div class="api-name">{{ api.apiName }}</div>
              <div class="api-brief">
                <span
                  class="method-badge"
                  :class="methodClass(api.requestMethod)"
                  >{{ api.requestMethod }}</span
                >
                <span class="url-brief">{{ api.requestUrl }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧展示区域 -->
    <div class="content">
      <div v-if="selectedApi" class="api-detail-container">
        <div class="api-header">
          <div class="api-title-section">
            <h2>{{ selectedApi.apiName }}</h2>
            <p class="annotation" v-if="selectedApi.annotation">
              {{ selectedApi.annotation }}
            </p>
          </div>
          <div class="api-actions">
            <button class="action-btn edit-btn" @click="showEditApiForm">
              <i class="fas fa-edit"></i> 编辑
            </button>
            <button class="action-btn delete-btn" @click="confirmDeleteApi">
              <i class="fas fa-trash"></i> 删除
            </button>
          </div>
        </div>

        <div class="api-section">
          <h3>请求信息</h3>
          <div class="request-info">
            <div class="method-url">
              <span
                class="method"
                :class="methodClass(selectedApi.requestMethod)"
                >{{ selectedApi.requestMethod }}</span
              >
              <span class="url">{{ selectedApi.requestUrl }}</span>
            </div>

            <div class="section">
              <h4>Headers</h4>
              <pre>{{ formatJson(selectedApi.requestHeaders) }}</pre>
            </div>

            <div class="section" v-if="selectedApi.requestParams.length > 0">
              <h4>请求体参数</h4>
              <table>
                <thead>
                  <tr>
                    <th>参数名</th>
                    <th>类型</th>
                    <th>是否必填</th>
                    <th>测试值</th>
                  </tr>
                </thead>
                <tbody>
                  <tr
                    v-for="(field, index) in selectedApi.requestParams"
                    :key="index"
                  >
                    <td>{{ field.fieldName }}</td>
                    <td>{{ field.type }}</td>
                    <td>{{ field.required ? "是" : "否" }}</td>
                    <td>
                      <input
                        type="text"
                        v-model="testParams[field.fieldName]"
                        :placeholder="'输入' + field.fieldName"
                        class="param-input"
                      />
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>

            <button class="test-button" @click="testApi">
              <i class="fas fa-play"></i> 测试API
            </button>
          </div>
        </div>

        <!-- 请求预览区域 -->
        <div class="api-section" v-if="axiosRequestConfig">
          <h3>
            请求预览
            <button
              class="copy-btn"
              @click="copyRequestPreview"
              :title="copySuccess ? '已复制!' : '复制请求'"
            >
              <i class="fas" :class="copySuccess ? 'fa-check' : 'fa-copy'"></i>
              {{ copySuccess ? "已复制" : "复制" }}
            </button>
          </h3>
          <div class="request-preview">
            <pre>{{ formatJson(axiosRequestConfig) }}</pre>
          </div>
        </div>

        <div class="api-section" v-if="testResult">
          <h3>测试结果</h3>
          <div class="result-header">
            <span class="status-code" :class="resultClass">{{
              testResult.status
            }}</span>
            <span class="response-time">{{ testResult.time }}ms</span>
          </div>
          <pre class="result-body">{{ formatJson(testResult.data) }}</pre>
        </div>
      </div>

      <div v-else class="empty-state">
        <div class="empty-icon">
          <i class="fas fa-file-code"></i>
        </div>
        <h2>请选择左侧的 API 查看详情</h2>
        <p>从左侧列表中选择一个API，查看其详细信息和测试接口</p>
      </div>
    </div>

    <!-- 添加/编辑API的弹窗表单 -->
    <div
      class="modal-backdrop"
      v-if="showApiForm"
      @click="closeModalOnBackdrop"
    >
      <div class="modal" @click.stop>
        <div class="modal-header">
          <h3>{{ isEditing ? "编辑API" : "添加新API" }}</h3>
          <button class="close-btn" @click="showApiForm = false">
            &times;
          </button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="saveApi">
            <div class="form-group">
              <label>API名称:</label>
              <input type="text" v-model="newApi.apiName" required />
            </div>

            <div class="form-group">
              <label>API描述:</label>
              <textarea v-model="newApi.annotation" rows="2"></textarea>
            </div>

            <div class="form-group">
              <label>请求URL:</label>
              <input
                type="text"
                v-model="newApi.requestUrl"
                required
                placeholder="例如: http://example.com/api"
              />
            </div>

            <div class="form-group">
              <label>请求方法:</label>
              <select v-model="newApi.requestMethod" required>
                <option value="GET">GET</option>
                <option value="POST">POST</option>
                <option value="PUT">PUT</option>
                <option value="DELETE">DELETE</option>
                <option value="PATCH">PATCH</option>
              </select>
            </div>

            <div class="form-group">
              <label>请求头(Headers):</label>
              <button type="button" class="add-header-btn" @click="addHeader">
                <i class="fas fa-plus"></i> 添加Header
              </button>
              <div
                v-for="(header, hIndex) in newApi.requestHeaders"
                :key="hIndex"
                class="header-item"
              >
                <input
                  type="text"
                  v-model="header.headerKey"
                  placeholder="Key"
                  required
                />
                <input
                  type="text"
                  v-model="header.headerValue"
                  placeholder="Value"
                />
                <button
                  type="button"
                  class="remove-btn"
                  @click="removeHeader(hIndex)"
                  :disabled="newApi.requestHeaders.length <= 1"
                >
                  <i class="fas fa-minus"></i>
                </button>
              </div>
            </div>

            <div class="form-group">
              <label>请求参数:</label>
              <button type="button" class="add-param-btn" @click="addParam">
                <i class="fas fa-plus"></i> 添加参数
              </button>
              <table class="params-table">
                <thead>
                  <tr>
                    <th>参数名</th>
                    <th>类型</th>
                    <th>是否必填</th>
                    <th>操作</th>
                  </tr>
                </thead>
                <tbody>
                  <tr
                    v-for="(param, pIndex) in newApi.requestParams"
                    :key="pIndex"
                  >
                    <td>
                      <input
                        type="text"
                        v-model="param.fieldName"
                        placeholder="参数名"
                        required
                      />
                    </td>
                    <td>
                      <select v-model="param.type" required>
                        <option value="string">string</option>
                        <option value="int">int</option>
                        <option value="number">number</option>
                        <option value="boolean">boolean</option>
                        <option value="object">object</option>
                      </select>
                    </td>
                    <td>
                      <select v-model="param.required">
                        <option value="true">是</option>
                        <option value="false">否</option>
                      </select>
                    </td>
                    <td>
                      <button
                        type="button"
                        class="remove-btn"
                        @click="removeParam(pIndex)"
                      >
                        <i class="fas fa-minus"></i>
                      </button>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>

            <div class="form-actions">
              <button
                type="button"
                class="cancel-btn"
                @click="showApiForm = false"
              >
                取消
              </button>
              <button type="submit" class="save-btn">保存</button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- 确认删除弹窗 -->
    <div
      class="modal-backdrop"
      v-if="showConfirmDialog"
      @click="closeModalOnBackdrop"
    >
      <div class="confirm-modal" @click.stop>
        <div class="modal-header">
          <h3>确认删除</h3>
          <button class="close-btn" @click="showConfirmDialog = false">
            &times;
          </button>
        </div>
        <div class="modal-body">
          <p>{{ confirmMessage }}</p>
          <div class="form-actions">
            <button
              type="button"
              class="cancel-btn"
              @click="showConfirmDialog = false"
            >
              取消
            </button>
            <button type="button" class="delete-btn" @click="confirmAction">
              确认删除
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, onMounted } from "vue";
import axios from "axios";

// API基础路径
const API_BASE_URL = "http://8.138.152.141:8080";

// 存储分组列表
const grouplist = ref([]);
// 存储选中的API
const selectedApi = ref(null);
// 测试参数
const testParams = ref({});
// 测试结果
const testResult = ref(null);
// 存储axios请求配置，用于预览
const axiosRequestConfig = ref(null);
// 复制状态
const copySuccess = ref(false);
// 显示添加/编辑API表单
const showApiForm = ref(false);
// 是否为编辑模式
const isEditing = ref(false);
// 当前编辑的API ID
const currentApiId = ref(null);
// 当前选中的分组ID和索引
const currentGroupId = ref(null);
const currentGroupIndex = ref(-1);
// 新API或编辑的API数据
const newApi = ref({
  groupId: null,
  apiName: "",
  annotation: "",
  requestUrl: "",
  requestMethod: "GET",
  sortOrder: 0,
  requestHeaders: [],
  requestParams: [],
});

// 确认对话框状态
const showConfirmDialog = ref(false);
const confirmMessage = ref("");
const confirmAction = ref(null);

// 初始化时加载所有分组和API
onMounted(() => {
  fetchAllGroups();
});

// 获取所有分组
async function fetchAllGroups() {
  try {
    const response = await axios.get(`${API_BASE_URL}/api/groups`);

    // 为每个分组添加展开状态和API列表属性
    const groupsWithApi = response.data.map((group) => ({
      ...group,
      expanded: false,
      list: [],
    }));

    grouplist.value = groupsWithApi;

    // 为每个分组加载API
    for (let i = 0; i < grouplist.value.length; i++) {
      await fetchApisByGroupId(grouplist.value[i].id, i);
    }
  } catch (error) {
    console.error("获取分组失败:", error);
    alert("获取分组失败: " + (error.response?.data?.message || error.message));
  }
}

// 根据分组ID获取API列表
async function fetchApisByGroupId(groupId, groupIndex) {
  try {
    const response = await axios.get(
      `${API_BASE_URL}/api/infos/group/${groupId}`
    );

    // 更新对应分组的API列表
    if (grouplist.value[groupIndex]) {
      grouplist.value[groupIndex].list = response.data;
    }
  } catch (error) {
    console.error(`获取分组${groupId}的API失败:`, error);
  }
}

// 监听选中的API变化，初始化测试参数
watch(
  () => selectedApi.value,
  (newApi) => {
    if (newApi && newApi.requestParams) {
      const params = {};
      newApi.requestParams.forEach((field) => {
        // 根据类型设置默认测试值
        switch (field.type?.toLowerCase()) {
          case "int":
          case "number":
            params[field.fieldName] = 1;
            break;
          case "boolean":
            params[field.fieldName] = true;
            break;
          case "string":
            params[field.fieldName] = `test_${field.fieldName}`;
            break;
          default:
            params[field.fieldName] = "";
        }
      });
      testParams.value = params;
      // 清空之前的测试结果和请求预览
      testResult.value = null;
      axiosRequestConfig.value = null;
    }
  }
);

// 切换分组展开/收起
function toggleGroup(index) {
  grouplist.value[index].expanded = !grouplist.value[index].expanded;
}

// 选择API，在右侧显示详情
function selectApi(api) {
  selectedApi.value = { ...api };
}

// 创建新分组
async function createGroup() {
  const groupName = prompt("请输入新分组名称:");
  if (!groupName) return;

  try {
    const response = await axios.post(`${API_BASE_URL}/api/groups`, {
      groupName,
      description: "",
      sortOrder: 0,
    });

    const newGroup = response.data;

    // 添加到分组列表并设置展开状态
    grouplist.value.push({
      ...newGroup,
      expanded: false,
      list: [],
    });

    // 排序分组列表
    sortGroups();
  } catch (error) {
    console.error("创建分组失败:", error);
    alert("创建分组失败: " + (error.response?.data?.message || error.message));
  }
}

// 删除分组
function deleteGroup(groupId, index) {
  const group = grouplist.value[index];
  showConfirmDialog.value = true;
  confirmMessage.value = `确定要删除分组"${group.groupName}"吗？删除后该分组下的所有API也将被删除。`;
  confirmAction.value = async () => {
    try {
      await axios.delete(`${API_BASE_URL}/api/groups/${groupId}`);

      // 从列表中移除分组
      grouplist.value.splice(index, 1);

      // 如果删除的是当前选中API所在的分组，取消选中
      if (selectedApi.value && selectedApi.value.groupId === groupId) {
        selectedApi.value = null;
      }

      showConfirmDialog.value = false;
    } catch (error) {
      console.error("删除分组失败:", error);
      alert(
        "删除分组失败: " + (error.response?.data?.message || error.message)
      );
      showConfirmDialog.value = false;
    }
  };
}

// 显示添加API的表单
function showAddApiForm(groupId, groupIndex) {
  currentGroupId.value = groupId;
  currentGroupIndex.value = groupIndex;
  isEditing.value = false;
  currentApiId.value = null;

  // 重置表单数据
  newApi.value = {
    groupId,
    apiName: "",
    annotation: "",
    requestUrl: "",
    requestMethod: "GET",
    sortOrder: 0,
    requestHeaders: [
      { headerKey: "Content-Type", headerValue: "application/json" },
    ],
    requestParams: [],
  };

  showApiForm.value = true;
}

// 显示编辑API的表单
function showEditApiForm() {
  if (!selectedApi.value) return;

  isEditing.value = true;
  currentApiId.value = selectedApi.value.id;
  currentGroupId.value = selectedApi.value.groupId;

  // 找到当前API所在的分组索引
  currentGroupIndex.value = grouplist.value.findIndex(
    (group) => group.id === selectedApi.value.groupId
  );

  // 填充表单数据
  newApi.value = {
    groupId: selectedApi.value.groupId,
    apiName: selectedApi.value.apiName,
    annotation: selectedApi.value.annotation,
    requestUrl: selectedApi.value.requestUrl,
    requestMethod: selectedApi.value.requestMethod,
    sortOrder: selectedApi.value.sortOrder || 0,
    requestHeaders: [...selectedApi.value.requestHeaders],
    requestParams: [...selectedApi.value.requestParams],
  };

  showApiForm.value = true;
}

// 保存API（新增或编辑）
async function saveApi() {
  if (!currentGroupId.value) return;

  try {
    let response;

    if (isEditing.value && currentApiId.value) {
      // 编辑API
      response = await axios.put(
        `${API_BASE_URL}/api/infos/${currentApiId.value}`,
        newApi.value
      );
    } else {
      // 新增API
      response = await axios.post(`${API_BASE_URL}/api/infos`, newApi.value);
    }

    const savedApi = response.data;

    // 更新分组中的API列表
    if (currentGroupIndex.value !== -1) {
      if (isEditing.value) {
        // 编辑模式 - 更新现有API
        const apiIndex = grouplist.value[
          currentGroupIndex.value
        ].list.findIndex((api) => api.id === currentApiId.value);
        if (apiIndex !== -1) {
          grouplist.value[currentGroupIndex.value].list.splice(
            apiIndex,
            1,
            savedApi
          );
        }
      } else {
        // 新增模式 - 添加新API
        grouplist.value[currentGroupIndex.value].list.push(savedApi);
      }

      // 排序API列表
      sortApisInGroup(currentGroupIndex.value);

      // 展开当前分组
      grouplist.value[currentGroupIndex.value].expanded = true;
    }

    // 如果是编辑，更新选中的API
    if (isEditing.value && selectedApi.value?.id === currentApiId.value) {
      selectedApi.value = savedApi;
    }

    // 关闭表单
    showApiForm.value = false;
  } catch (error) {
    console.error("保存API失败:", error);
    alert("保存API失败: " + (error.response?.data?.message || error.message));
  }
}

// 确认删除API
function confirmDeleteApi() {
  if (!selectedApi.value) return;

  showConfirmDialog.value = true;
  confirmMessage.value = `确定要删除API"${selectedApi.value.apiName}"吗？`;
  confirmAction.value = async () => {
    try {
      await axios.delete(`${API_BASE_URL}/api/infos/${selectedApi.value.id}`);

      // 从分组列表中移除API
      if (currentGroupIndex.value !== -1) {
        const apiIndex = grouplist.value[
          currentGroupIndex.value
        ].list.findIndex((api) => api.id === selectedApi.value.id);
        if (apiIndex !== -1) {
          grouplist.value[currentGroupIndex.value].list.splice(apiIndex, 1);
        }
      }

      // 取消选中状态
      selectedApi.value = null;
      showConfirmDialog.value = false;
    } catch (error) {
      console.error("删除API失败:", error);
      alert("删除API失败: " + (error.response?.data?.message || error.message));
      showConfirmDialog.value = false;
    }
  };
}

// 添加请求头
function addHeader() {
  newApi.value.requestHeaders.push({ headerKey: "", headerValue: "" });
}

// 移除请求头
function removeHeader(index) {
  newApi.value.requestHeaders.splice(index, 1);
}

// 添加请求参数
function addParam() {
  newApi.value.requestParams.push({
    fieldName: "",
    type: "string",
    required: true,
    sortOrder: newApi.value.requestParams.length,
  });
}

// 移除请求参数
function removeParam(index) {
  newApi.value.requestParams.splice(index, 1);
  // 更新排序号
  newApi.value.requestParams.forEach((param, i) => {
    param.sortOrder = i;
  });
}

// 格式化JSON显示
function formatJson(json) {
  if (!json) return "";
  try {
    return JSON.stringify(json, null, 2);
  } catch (e) {
    return json.toString();
  }
}

// 根据请求方法返回不同的样式类
function methodClass(method) {
  if (!method) return "method-default";

  switch (method.toUpperCase()) {
    case "GET":
      return "method-get";
    case "POST":
      return "method-post";
    case "PUT":
      return "method-put";
    case "DELETE":
      return "method-delete";
    default:
      return "method-default";
  }
}

// 根据结果状态返回样式类
function resultClass() {
  if (!testResult.value) return "";
  const status = testResult.value.status;
  if (status >= 200 && status < 300) return "success";
  if (status >= 300 && status < 400) return "redirect";
  if (status >= 400 && status < 500) return "client-error";
  if (status >= 500) return "server-error";
  return "";
}

// 测试API
async function testApi() {
  if (!selectedApi.value) return;

  const api = selectedApi.value;
  let url = api.requestUrl;
  const method = api.requestMethod.toUpperCase();

  // 重置测试结果和请求预览
  testResult.value = null;
  axiosRequestConfig.value = null;

  try {
    // 记录开始时间
    const startTime = Date.now();

    // 构建请求头
    const headers = {};
    api.requestHeaders.forEach((header) => {
      if (header.headerKey) {
        headers[header.headerKey] = header.headerValue || "";
      }
    });

    // 构建请求参数
    const requestOptions = {
      method: method,
      headers: headers,
    };

    // 如果是POST、PUT等方法，添加请求体
    if (
      ["POST", "PUT", "PATCH"].includes(method) &&
      api.requestParams &&
      api.requestParams.length > 0
    ) {
      // 转换参数类型
      const body = {};
      Object.keys(testParams.value).forEach((key) => {
        const field = api.requestParams.find((f) => f.fieldName === key);
        if (field) {
          switch (field.type?.toLowerCase()) {
            case "int":
              body[key] = parseInt(testParams.value[key], 10) || 0;
              break;
            case "number":
              body[key] = parseFloat(testParams.value[key]) || 0;
              break;
            case "boolean":
              body[key] =
                testParams.value[key] === "true" ||
                testParams.value[key] === true;
              break;
            default:
              body[key] = testParams.value[key];
          }
        }
      });
      requestOptions.data = body;
    } else if (
      method === "GET" &&
      api.requestParams &&
      api.requestParams.length > 0
    ) {
      // GET方法添加查询参数
      const params = new URLSearchParams();
      Object.keys(testParams.value).forEach((key) => {
        params.append(key, testParams.value[key]);
      });
      const separator = url.includes("?") ? "&" : "?";
      url += separator + params.toString();
    }

    // 保存完整的axios请求配置，用于预览
    axiosRequestConfig.value = {
      url: url,
      ...requestOptions,
    };

    // 发送请求
    const response = await axios({
      url: url,
      ...requestOptions,
    });
    const responseTime = Date.now() - startTime;

    // 保存测试结果
    testResult.value = {
      status: response.status,
      statusText: response.statusText,
      time: responseTime,
      data: response.data,
    };
  } catch (error) {
    // 处理错误
    const responseTime = Date.now() - startTime;
    testResult.value = {
      status: error.response?.status || "ERROR",
      time: responseTime,
      data: error.response?.data || {
        message: error.message,
        stack: error.stack,
      },
    };
  }
}

// 复制请求预览
function copyRequestPreview() {
  if (!axiosRequestConfig.value) return;

  const requestStr = formatJson(axiosRequestConfig.value);
  navigator.clipboard
    .writeText(requestStr)
    .then(() => {
      copySuccess.value = true;
      setTimeout(() => {
        copySuccess.value = false;
      }, 2000);
    })
    .catch((err) => {
      console.error("无法复制内容: ", err);
      alert("复制失败，请手动复制");
    });
}

// 点击背景关闭弹窗
function closeModalOnBackdrop() {
  showApiForm.value = false;
  showConfirmDialog.value = false;
}

// 按排序号排序分组
function sortGroups() {
  grouplist.value.sort((a, b) => (a.sortOrder || 0) - (b.sortOrder || 0));
}

// 按排序号排序分组内的API
function sortApisInGroup(groupIndex) {
  if (grouplist.value[groupIndex]) {
    grouplist.value[groupIndex].list.sort(
      (a, b) => (a.sortOrder || 0) - (b.sortOrder || 0)
    );
  }
}
</script>

<style lang="scss">
// 引入Font Awesome图标库
@import url("https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0-beta3/css/all.min.css");

:root {
  --primary-color: #3b82f6;
  --primary-dark: #2563eb;
  --primary-light: #eff6ff;
  --success-color: #10b981;
  --success-light: #f0fdf4;
  --danger-color: #ef4444;
  --danger-light: #fee2e2;
  --warning-color: #f59e0b;
  --warning-light: #fffbeb;
  --info-color: #06b6d4;
  --info-light: #ecfeff;
  --dark-color: #1e293b;
  --light-color: #f8fafc;
  --gray-color: #64748b;
  --border-color: #e2e8f0;
  --shadow-sm: 0 1px 3px rgba(0, 0, 0, 0.1);
  --shadow-md: 0 4px 6px -1px rgba(0, 0, 0, 0.1),
    0 2px 4px -1px rgba(0, 0, 0, 0.06);
  --shadow-lg: 0 10px 15px -3px rgba(0, 0, 0, 0.1),
    0 4px 6px -2px rgba(0, 0, 0, 0.05);
  --radius-sm: 4px;
  --radius-md: 6px;
  --radius-lg: 8px;
  --transition: all 0.2s ease;
}

body,
html {
  padding: 0;
  margin: 0;
  background-color: #f1f5f9;
  font-family: "Inter", "Segoe UI", Tahoma, Geneva, Verdana, sans-serif;
  color: var(--dark-color);
  height: 100%;
}

.main {
  display: flex;
  height: 100vh;
  overflow: hidden;

  .sidebar {
    background-color: var(--dark-color);
    width: 320px;
    display: flex;
    flex-direction: column;
    box-shadow: var(--shadow-md);
    z-index: 10;
    transition: var(--transition);

    .sidebar-header {
      padding: 16px;
      border-bottom: 1px solid rgba(255, 255, 255, 0.1);

      h1 {
        margin: 0 0 12px 0;
        color: #fff;
        font-size: 1.4rem;
        font-weight: 600;
        display: flex;
        align-items: center;
        gap: 8px;
      }
    }

    .groups-list {
      flex: 1;
      overflow-y: auto;
      padding: 8px;

      &::-webkit-scrollbar {
        width: 6px;
      }

      &::-webkit-scrollbar-track {
        background: rgba(255, 255, 255, 0.05);
      }

      &::-webkit-scrollbar-thumb {
        background: rgba(255, 255, 255, 0.2);
        border-radius: 3px;
      }
    }

    .apibox {
      margin-bottom: 8px;
      border-radius: var(--radius-md);
      overflow: hidden;
      background-color: #1e293b;
      transition: var(--transition);

      &:hover {
        transform: translateX(2px);
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
      }

      .group-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 0 12px;

        .group-title {
          flex: 1;
          padding: 12px 0;
          cursor: pointer;
          color: #f8fafc;
          font-weight: 500;
          display: flex;
          align-items: center;
          gap: 8px;
          transition: var(--transition);

          &:hover {
            color: var(--primary-color);
          }

          .expand-icon {
            font-size: 1.2rem;
            width: 20px;
            text-align: center;
            color: #94a3b8;
          }
        }

        .group-actions {
          display: flex;
          align-items: center;
        }
      }

      .api-list {
        padding: 8px 12px 12px;
        background-color: #0f172a;
        border-top: 1px solid rgba(255, 255, 255, 0.05);
        animation: fadeIn 0.2s ease;

        .add-api-btn {
          width: 100%;
          background-color: rgba(59, 130, 246, 0.1);
          color: var(--primary-color);
          border: 1px dashed var(--primary-color);
          padding: 8px 12px;
          border-radius: var(--radius-sm);
          cursor: pointer;
          font-size: 0.9rem;
          display: flex;
          align-items: center;
          justify-content: center;
          gap: 6px;
          margin-bottom: 10px;
          transition: var(--transition);

          &:hover {
            background-color: rgba(59, 130, 246, 0.2);
            transform: translateY(-1px);
          }
        }

        .api-item {
          margin-bottom: 6px;
          background-color: #1e293b;
          border-radius: var(--radius-sm);
          padding: 10px;
          cursor: pointer;
          transition: var(--transition);
          border-left: 3px solid transparent;

          &:hover {
            background-color: #334155;
            transform: translateX(3px);
          }

          &.selected {
            background-color: #334155;
            border-left-color: var(--primary-color);
          }

          .api-name {
            font-weight: 500;
            color: #f8fafc;
            margin-bottom: 4px;
            font-size: 0.95rem;
          }

          .api-brief {
            display: flex;
            align-items: center;
            gap: 8px;
            color: #94a3b8;
            font-size: 0.85rem;

            .method-badge {
              padding: 2px 6px;
              border-radius: 3px;
              font-size: 0.75rem;
              color: white;
              text-transform: uppercase;
              font-weight: 600;
            }

            .url-brief {
              white-space: nowrap;
              overflow: hidden;
              text-overflow: ellipsis;
              flex: 1;
            }
          }
        }
      }
    }
  }

  .content {
    flex: 1;
    padding: 24px;
    overflow-y: auto;
    background-color: #f8fafc;

    &::-webkit-scrollbar {
      width: 8px;
    }

    &::-webkit-scrollbar-track {
      background: #f1f5f9;
    }

    &::-webkit-scrollbar-thumb {
      background: #cbd5e1;
      border-radius: 4px;
    }

    &::-webkit-scrollbar-thumb:hover {
      background: #94a3b8;
    }

    .empty-state {
      height: 100%;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      color: #94a3b8;
      padding: 20px;
      text-align: center;

      .empty-icon {
        font-size: 4rem;
        margin-bottom: 20px;
        color: #cbd5e1;
        transition: var(--transition);
      }

      &:hover .empty-icon {
        transform: scale(1.05) rotate(5deg);
        color: var(--primary-color);
      }

      h2 {
        margin: 0 0 10px 0;
        font-weight: 500;
        color: #334155;
      }

      p {
        margin: 0;
        max-width: 500px;
        line-height: 1.6;
      }
    }

    .api-detail-container {
      background: white;
      border-radius: var(--radius-lg);
      padding: 24px;
      box-shadow: var(--shadow-md);
      max-width: 1200px;
      margin: 0 auto;
      animation: fadeIn 0.3s ease;

      .api-header {
        margin-bottom: 24px;
        padding-bottom: 16px;
        border-bottom: 1px solid var(--border-color);
        display: flex;
        justify-content: space-between;
        align-items: flex-start;
        flex-wrap: wrap;
        gap: 16px;

        .api-title-section {
          flex: 1;
        }

        h2 {
          margin: 0 0 8px 0;
          color: var(--dark-color);
          font-size: 1.6rem;
          font-weight: 600;
        }

        .annotation {
          color: #64748b;
          margin: 0;
          font-style: italic;
          line-height: 1.6;
        }
      }

      .api-section {
        margin-bottom: 32px;
        position: relative;

        h3 {
          color: var(--dark-color);
          border-left: 3px solid var(--primary-color);
          padding-left: 12px;
          margin-top: 0;
          margin-bottom: 16px;
          font-size: 1.2rem;
          font-weight: 600;
          display: flex;
          align-items: center;
          gap: 8px;
        }
      }

      .request-info {
        .method-url {
          display: flex;
          align-items: center;
          gap: 12px;
          margin-bottom: 24px;
          flex-wrap: wrap;

          .method {
            padding: 6px 12px;
            border-radius: var(--radius-sm);
            color: white;
            font-weight: 600;
            font-size: 0.9rem;
            text-transform: uppercase;
            box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
          }

          .url {
            color: var(--dark-color);
            font-family: "Consolas", "Monaco", monospace;
            word-break: break-all;
            flex: 1;
            min-width: 300px;
          }
        }

        .section {
          margin-bottom: 24px;
          background-color: #f8fafc;
          border-radius: var(--radius-md);
          padding: 16px;
          border: 1px solid var(--border-color);
          transition: var(--transition);

          &:hover {
            border-color: #bfdbfe;
            background-color: var(--primary-light);
          }

          h4 {
            color: #334155;
            margin-bottom: 12px;
            font-size: 1rem;
            display: flex;
            align-items: center;
            gap: 8px;

            i {
              color: #64748b;
            }
          }

          pre {
            background-color: #0f172a;
            padding: 16px;
            border-radius: var(--radius-sm);
            overflow-x: auto;
            font-family: "Consolas", "Monaco", monospace;
            color: #e2e8f0;
            margin: 0;
            line-height: 1.5;
            font-size: 0.9rem;
            transition: var(--transition);

            &::-webkit-scrollbar {
              height: 6px;
            }

            &::-webkit-scrollbar-track {
              background: rgba(255, 255, 255, 0.05);
            }

            &::-webkit-scrollbar-thumb {
              background: rgba(255, 255, 255, 0.2);
              border-radius: 3px;
            }
          }

          table {
            width: 100%;
            border-collapse: collapse;
            background-color: white;
            border-radius: var(--radius-sm);
            overflow: hidden;
            box-shadow: var(--shadow-sm);

            th,
            td {
              padding: 12px 16px;
              text-align: left;
              border-bottom: 1px solid var(--border-color);
            }

            th {
              background-color: #f8fafc;
              font-weight: 600;
              color: var(--dark-color);
              white-space: nowrap;
            }

            tr:last-child td {
              border-bottom: none;
            }

            tr:hover td {
              background-color: #f8fafc;
            }

            .param-input {
              width: 100%;
              padding: 8px 10px;
              border: 1px solid #ddd;
              border-radius: var(--radius-sm);
              box-sizing: border-box;
              font-family: inherit;
              transition: var(--transition);

              &:focus {
                border-color: var(--primary-color);
                outline: none;
                box-shadow: 0 0 0 2px rgba(59, 130, 246, 0.2);
              }
            }
          }
        }
      }

      .test-button {
        background-color: var(--primary-color);
        color: white;
        border: none;
        padding: 10px 20px;
        border-radius: var(--radius-sm);
        cursor: pointer;
        font-weight: 600;
        display: inline-flex;
        align-items: center;
        gap: 8px;
        transition: var(--transition);
        font-size: 0.9rem;
        box-shadow: 0 2px 4px rgba(59, 130, 246, 0.2);

        &:hover {
          background-color: var(--primary-dark);
          transform: translateY(-2px);
          box-shadow: 0 4px 8px rgba(59, 130, 246, 0.3);
        }

        &:active {
          transform: translateY(0);
        }
      }

      .request-preview {
        background-color: #0f172a;
        border-radius: var(--radius-sm);
        position: relative;
        transition: var(--transition);

        &:hover {
          box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
        }

        pre {
          margin: 0;
          padding: 16px;
          overflow-x: auto;
          color: #e2e8f0;
          font-family: "Consolas", "Monaco", monospace;
          font-size: 0.9rem;
          max-height: 300px;
          overflow-y: auto;
        }
      }

      .copy-btn {
        position: absolute;
        top: 0;
        right: 0;
        background-color: var(--primary-color);
        color: white;
        border: none;
        padding: 4px 10px;
        border-radius: 0 var(--radius-sm) 0 var(--radius-sm);
        cursor: pointer;
        font-size: 0.8rem;
        display: flex;
        align-items: center;
        gap: 4px;
        transition: var(--transition);

        &:hover {
          background-color: var(--primary-dark);
        }

        &.copied {
          background-color: var(--success-color);
        }
      }

      .result-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 12px;
        flex-wrap: wrap;
        gap: 10px;

        .status-code {
          padding: 4px 10px;
          border-radius: var(--radius-sm);
          font-weight: 600;
          color: white;
          font-size: 0.9rem;
          box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
        }

        .success {
          background-color: var(--success-color);
        }

        .redirect {
          background-color: var(--primary-color);
        }

        .client-error {
          background-color: var(--warning-color);
        }

        .server-error {
          background-color: var(--danger-color);
        }

        .response-time {
          color: #64748b;
          font-size: 0.9rem;
          display: flex;
          align-items: center;
          gap: 6px;
        }
      }

      .result-body {
        max-height: 400px;
        overflow-y: auto;
        background-color: #0f172a;
        color: #e2e8f0;
        border-radius: var(--radius-sm);
        padding: 16px;
        font-family: "Consolas", "Monaco", monospace;
        font-size: 0.9rem;
      }
    }
  }
}

// 按钮样式
.primary-btn {
  width: 100%;
  background-color: var(--primary-color);
  color: white;
  border: none;
  padding: 10px 16px;
  border-radius: var(--radius-sm);
  cursor: pointer;
  font-weight: 600;
  transition: var(--transition);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  box-shadow: 0 2px 4px rgba(59, 130, 246, 0.2);

  &:hover {
    background-color: var(--primary-dark);
    transform: translateY(-2px);
    box-shadow: 0 4px 8px rgba(59, 130, 246, 0.3);
  }
}

.action-btn {
  background: none;
  border: none;
  cursor: pointer;
  transition: var(--transition);
  padding: 6px;
  border-radius: var(--radius-sm);
  display: flex;
  align-items: center;
  justify-content: center;

  &:hover {
    background-color: rgba(255, 255, 255, 0.1);
  }

  i {
    font-size: 1rem;
  }
}

.edit-btn {
  color: var(--primary-color);
  margin-right: 8px;
  background-color: var(--primary-light);
  padding: 6px 12px;
  font-size: 0.9rem;
  gap: 6px;
  border-radius: var(--radius-sm);

  &:hover {
    background-color: #dbeafe;
    transform: translateY(-1px);
  }
}

.delete-btn,
.delete-group {
  color: var(--danger-color);
  background-color: var(--danger-light);
  padding: 6px 12px;
  font-size: 0.9rem;
  gap: 6px;
  border-radius: var(--radius-sm);

  &:hover {
    background-color: #fecaca;
    transform: translateY(-1px);
  }
}

.api-actions {
  display: flex;
  align-items: center;
}

// 方法类型样式
.method-get {
  background-color: var(--success-color);
}

.method-post {
  background-color: var(--primary-color);
}

.method-put {
  background-color: var(--warning-color);
}

.method-delete {
  background-color: var(--danger-color);
}

.method-default {
  background-color: #64748b;
}

// 弹窗样式
.modal-backdrop {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  backdrop-filter: blur(2px);
  padding: 20px;
  box-sizing: border-box;
  opacity: 0;
  animation: fadeIn 0.2s ease forwards;
}

.modal,
.confirm-modal {
  background-color: white;
  border-radius: var(--radius-lg);
  width: 100%;
  max-width: 800px;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: var(--shadow-lg);
  animation: modalFadeIn 0.3s;
}

.confirm-modal {
  max-width: 400px;
}

@keyframes modalFadeIn {
  from {
    opacity: 0;
    transform: translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

.modal-header {
  padding: 16px 20px;
  border-bottom: 1px solid var(--border-color);
  display: flex;
  justify-content: space-between;
  align-items: center;

  h3 {
    margin: 0;
    color: var(--dark-color);
    font-size: 1.2rem;
    font-weight: 600;
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .close-btn {
    background: none;
    border: none;
    font-size: 1.5rem;
    cursor: pointer;
    color: #64748b;
    width: auto;
    height: auto;
    margin: 0;
    padding: 0 5px;
    transition: var(--transition);
    border-radius: 50%;

    &:hover {
      color: var(--danger-color);
      background: var(--danger-light);
    }
  }
}

.modal-body {
  padding: 20px;
}

.form-group {
  margin-bottom: 20px;

  label {
    display: block;
    margin-bottom: 8px;
    font-weight: 600;
    color: var(--dark-color);
  }

  input,
  textarea,
  select {
    width: 100%;
    padding: 10px 12px;
    border: 1px solid #ddd;
    border-radius: var(--radius-sm);
    box-sizing: border-box;
    font-family: inherit;
    font-size: 0.95rem;
    transition: var(--transition);

    &:focus {
      border-color: var(--primary-color);
      outline: none;
      box-shadow: 0 0 0 2px rgba(59, 130, 246, 0.2);
    }
  }

  textarea {
    resize: vertical;
    min-height: 80px;
  }
}

.add-header-btn,
.add-param-btn {
  width: auto !important;
  background-color: #f1f5f9 !important;
  color: #334155 !important;
  padding: 6px 12px !important;
  height: auto !important;
  margin-bottom: 10px !important;
  display: inline-flex !important;
  align-items: center !important;
  gap: 6px !important;
  border: 1px solid #ddd !important;
  font-weight: 500 !important;
  border-radius: var(--radius-sm) !important;

  &:hover {
    background-color: #e2e8f0 !important;
    transform: translateY(-1px) !important;
  }
}

.header-item {
  display: flex;
  gap: 10px;
  margin-bottom: 10px;

  input {
    flex: 1;
  }
}

.params-table {
  width: 100%;
  border-collapse: collapse;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-sm);
  overflow: hidden;

  th,
  td {
    padding: 12px;
    text-align: left;
    border-bottom: 1px solid var(--border-color);
  }

  th {
    background-color: #f8fafc;
    font-weight: 600;
    color: var(--dark-color);
  }

  tr:last-child td {
    border-bottom: none;
  }

  tr:hover td {
    background-color: #f8fafc;
  }

  input,
  select {
    width: 100%;
    padding: 8px 10px;
  }
}

.remove-btn {
  background-color: #f8fafc !important;
  color: var(--danger-color) !important;
  width: auto !important;
  height: auto !important;
  padding: 6px 10px !important;
  margin: 0 !important;
  border: 1px solid var(--border-color) !important;
  border-radius: var(--radius-sm) !important;

  &:hover {
    background-color: #fee2e2 !important;
  }

  &:disabled {
    color: #cbd5e1 !important;
    cursor: not-allowed;
    background-color: #f8fafc !important;
  }
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 30px;
}

.cancel-btn {
  background-color: #f1f5f9 !important;
  color: #334155 !important;
  width: auto !important;
  padding: 8px 16px !important;
  border: 1px solid var(--border-color) !important;
  font-weight: 500 !important;
  border-radius: var(--radius-sm) !important;
  transition: var(--transition) !important;

  &:hover {
    background-color: #e2e8f0 !important;
  }
}

.save-btn {
  background-color: var(--primary-color) !important;
  color: white !important;
  width: auto !important;
  padding: 8px 16px !important;
  font-weight: 500 !important;
  border-radius: var(--radius-sm) !important;
  transition: var(--transition) !important;
  box-shadow: 0 2px 4px rgba(59, 130, 246, 0.2) !important;

  &:hover {
    background-color: var(--primary-dark) !important;
    transform: translateY(-1px) !important;
    box-shadow: 0 4px 8px rgba(59, 130, 246, 0.3) !important;
  }
}

// 响应式调整
@media (max-width: 768px) {
  .main {
    flex-direction: column;

    .sidebar {
      width: 100%;
      height: auto;
      max-height: 300px;
    }

    .content {
      padding: 16px;
    }
  }

  .method-url {
    flex-direction: column;
    align-items: flex-start !important;

    .method {
      width: 100%;
      text-align: center;
    }
  }

  .api-header {
    flex-direction: column;
    align-items: flex-start !important;
  }

  .api-actions {
    width: 100%;
    justify-content: flex-end;
  }
}
</style>
