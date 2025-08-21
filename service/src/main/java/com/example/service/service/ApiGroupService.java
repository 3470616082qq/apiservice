package com.example.service.service;


import java.util.List;

import com.example.service.dto.request.ApiGroupRequestDTO;
import com.example.service.dto.response.ApiGroupResponseDTO;

public interface ApiGroupService {
    // 获取所有分组
    List<ApiGroupResponseDTO> getAllGroups();
    
    // 根据ID获取分组
    ApiGroupResponseDTO getGroupById(Integer id);
    
    // 创建分组
    ApiGroupResponseDTO createGroup(ApiGroupRequestDTO requestDTO);
    
    // 更新分组
    ApiGroupResponseDTO updateGroup(Integer id, ApiGroupRequestDTO requestDTO);
    
    // 删除分组
    void deleteGroup(Integer id);
}