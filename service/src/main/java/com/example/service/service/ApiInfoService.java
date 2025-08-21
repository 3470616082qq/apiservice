package com.example.service.service;

import java.util.List;

import com.example.service.dto.request.ApiInfoRequestDTO;
import com.example.service.dto.response.ApiInfoResponseDTO;

public interface ApiInfoService {
    // 获取所有API
    List<ApiInfoResponseDTO> getAllApis();

    // 根据ID获取API
    ApiInfoResponseDTO getApiById(Integer id);

    // 根据分组ID获取API列表
    List<ApiInfoResponseDTO> getApisByGroupId(Integer groupId);

    // 创建API
    ApiInfoResponseDTO createApi(ApiInfoRequestDTO requestDTO);

    // 更新API
    ApiInfoResponseDTO updateApi(Integer id, ApiInfoRequestDTO requestDTO);

    // 删除API
    void deleteApi(Integer id);
}