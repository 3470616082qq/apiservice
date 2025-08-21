package com.example.service.service.impl;



import com.example.service.dto.request.ApiGroupRequestDTO;
import com.example.service.dto.response.ApiGroupResponseDTO;
import com.example.service.exception.DuplicateResourceException;
import com.example.service.exception.ResourceNotFoundException;
import com.example.service.model.ApiGroup;
import com.example.service.repository.ApiGroupRepository;
import com.example.service.repository.ApiInfoRepository;
import com.example.service.service.ApiGroupService;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApiGroupServiceImpl implements ApiGroupService {

    private final ApiGroupRepository apiGroupRepository;
    private final ApiInfoRepository apiInfoRepository;

    @Override
    public List<ApiGroupResponseDTO> getAllGroups() {
        return apiGroupRepository.findAllByOrderBySortOrderAsc().stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ApiGroupResponseDTO getGroupById(Integer id) {
        ApiGroup group = apiGroupRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("API分组不存在，ID: " + id));
        return convertToResponseDTO(group);
    }

    @Override
    @Transactional
    public ApiGroupResponseDTO createGroup(ApiGroupRequestDTO requestDTO) {
        // 检查分组名称是否已存在
        if (apiGroupRepository.existsByGroupName(requestDTO.getGroupName())) {
            throw new DuplicateResourceException("分组名称已存在: " + requestDTO.getGroupName());
        }
        
        ApiGroup group = new ApiGroup();
        BeanUtils.copyProperties(requestDTO, group);
        
        ApiGroup savedGroup = apiGroupRepository.save(group);
        return convertToResponseDTO(savedGroup);
    }

    @Override
    @Transactional
    public ApiGroupResponseDTO updateGroup(Integer id, ApiGroupRequestDTO requestDTO) {
        ApiGroup group = apiGroupRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("API分组不存在，ID: " + id));
        
        // 检查分组名称是否已被其他分组使用
        if (!group.getGroupName().equals(requestDTO.getGroupName()) && 
            apiGroupRepository.existsByGroupName(requestDTO.getGroupName())) {
            throw new DuplicateResourceException("分组名称已存在: " + requestDTO.getGroupName());
        }
        
        // 更新字段
        BeanUtils.copyProperties(requestDTO, group);
        
        ApiGroup updatedGroup = apiGroupRepository.save(group);
        return convertToResponseDTO(updatedGroup);
    }

    @Override
    @Transactional
    public void deleteGroup(Integer id) {
        // 检查分组是否存在
        if (!apiGroupRepository.existsById(id)) {
            throw new ResourceNotFoundException("API分组不存在，ID: " + id);
        }
        
        // 检查分组下是否有API
        if (apiInfoRepository.existsByGroupId(id)) {
            throw new IllegalStateException("分组下存在API，不能直接删除，请先删除分组下的API");
        }
        
        apiGroupRepository.deleteById(id);
    }

    /**
     * 转换实体类到响应DTO
     */
    private ApiGroupResponseDTO convertToResponseDTO(ApiGroup group) {
        ApiGroupResponseDTO responseDTO = new ApiGroupResponseDTO();
        BeanUtils.copyProperties(group, responseDTO);
        return responseDTO;
    }
}
