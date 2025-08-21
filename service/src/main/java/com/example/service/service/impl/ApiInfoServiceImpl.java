package com.example.service.service.impl;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.service.dto.request.ApiInfoRequestDTO;
import com.example.service.dto.request.ApiRequestHeaderDTO;
import com.example.service.dto.request.ApiRequestParamDTO;
import com.example.service.dto.response.ApiInfoResponseDTO;
import com.example.service.exception.ResourceNotFoundException;
import com.example.service.model.ApiGroup;
import com.example.service.model.ApiInfo;
import com.example.service.model.ApiRequestHeader;
import com.example.service.model.ApiRequestParam;
import com.example.service.repository.ApiGroupRepository;
import com.example.service.repository.ApiInfoRepository;
import com.example.service.repository.ApiRequestHeaderRepository;
import com.example.service.repository.ApiRequestParamRepository;
import com.example.service.service.ApiInfoService;
import com.example.service.utility.BeanConverter;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApiInfoServiceImpl implements ApiInfoService {

    private final ApiInfoRepository apiInfoRepository;
    private final ApiGroupRepository apiGroupRepository;
    private final ApiRequestHeaderRepository headerRepository;
    private final ApiRequestParamRepository paramRepository;
    private final BeanConverter beanConverter;

    @Override
    public List<ApiInfoResponseDTO> getAllApis() {
        return apiInfoRepository.findAll().stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ApiInfoResponseDTO getApiById(Integer id) {
        ApiInfo apiInfo = apiInfoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("API不存在，ID: " + id));
        return convertToResponseDTO(apiInfo);
    }

    @Override
    public List<ApiInfoResponseDTO> getApisByGroupId(Integer groupId) {
        // 检查分组是否存在
        if (!apiGroupRepository.existsById(groupId)) {
            throw new ResourceNotFoundException("API分组不存在，ID: " + groupId);
        }
        
        return apiInfoRepository.findByGroupIdOrderBySortOrderAsc(groupId).stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ApiInfoResponseDTO createApi(ApiInfoRequestDTO requestDTO) {
        // 检查分组是否存在
        ApiGroup group = apiGroupRepository.findById(requestDTO.getGroupId())
                .orElseThrow(() -> new ResourceNotFoundException("API分组不存在，ID: " + requestDTO.getGroupId()));
        
        // 保存API基本信息
        ApiInfo apiInfo = beanConverter.convert(requestDTO, ApiInfo.class);
        ApiInfo savedApi = apiInfoRepository.save(apiInfo);
        
        // 保存请求头
        saveRequestHeaders(savedApi.getId(), requestDTO.getRequestHeaders());
        
        // 保存请求参数
        saveRequestParams(savedApi.getId(), requestDTO.getRequestParams());
        
        return convertToResponseDTO(savedApi);
    }

    @Override
    @Transactional
    public ApiInfoResponseDTO updateApi(Integer id, ApiInfoRequestDTO requestDTO) {
        // 检查API是否存在
        ApiInfo apiInfo = apiInfoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("API不存在，ID: " + id));
        
        // 检查分组是否存在
        if (!apiGroupRepository.existsById(requestDTO.getGroupId())) {
            throw new ResourceNotFoundException("API分组不存在，ID: " + requestDTO.getGroupId());
        }
        
        // 更新API基本信息
        apiInfo.setApiName(requestDTO.getApiName());
        apiInfo.setGroupId(requestDTO.getGroupId());
        apiInfo.setAnnotation(requestDTO.getAnnotation());
        apiInfo.setRequestUrl(requestDTO.getRequestUrl());
        apiInfo.setRequestMethod(requestDTO.getRequestMethod());
        apiInfo.setSortOrder(requestDTO.getSortOrder());
        
        ApiInfo updatedApi = apiInfoRepository.save(apiInfo);
        
        // 先删除原有请求头和参数，再保存新的
        headerRepository.deleteByApiId(id);
        paramRepository.deleteByApiId(id);
        
        saveRequestHeaders(id, requestDTO.getRequestHeaders());
        saveRequestParams(id, requestDTO.getRequestParams());
        
        return convertToResponseDTO(updatedApi);
    }

    @Override
    @Transactional
    public void deleteApi(Integer id) {
        if (!apiInfoRepository.existsById(id)) {
            throw new ResourceNotFoundException("API不存在，ID: " + id);
        }
        
        // 级联删除请求头和参数
        headerRepository.deleteByApiId(id);
        paramRepository.deleteByApiId(id);
        
        apiInfoRepository.deleteById(id);
    }

    // 转换为响应DTO（包含关联数据）
    private ApiInfoResponseDTO convertToResponseDTO(ApiInfo apiInfo) {
        ApiInfoResponseDTO responseDTO = beanConverter.convert(apiInfo, ApiInfoResponseDTO.class);
        
        // 设置分组名称
        apiGroupRepository.findById(apiInfo.getGroupId()).ifPresent(
                group -> responseDTO.setGroupName(group.getGroupName())
        );
        
        // 设置请求头列表
        List<ApiRequestHeaderDTO> headers = headerRepository.findByApiIdOrderBySortOrderAsc(apiInfo.getId()).stream()
                .map(header -> beanConverter.convert(header, ApiRequestHeaderDTO.class))
                .collect(Collectors.toList());
        responseDTO.setRequestHeaders(headers);
        
        // 设置请求参数列表
        List<ApiRequestParamDTO> params = paramRepository.findByApiIdOrderBySortOrderAsc(apiInfo.getId()).stream()
                .map(param -> beanConverter.convert(param, ApiRequestParamDTO.class))
                .collect(Collectors.toList());
        responseDTO.setRequestParams(params);
        
        return responseDTO;
    }

    // 保存请求头列表
    private void saveRequestHeaders(Integer apiId, List<ApiRequestHeaderDTO> headerDTOs) {
        if (headerDTOs != null && !headerDTOs.isEmpty()) {
            List<ApiRequestHeader> headers = headerDTOs.stream()
                    .map(dto -> {
                        ApiRequestHeader header = beanConverter.convert(dto, ApiRequestHeader.class);
                        header.setApiId(apiId);
                        return header;
                    })
                    .collect(Collectors.toList());
            headerRepository.saveAll(headers);
        }
    }

    // 保存请求参数列表
    private void saveRequestParams(Integer apiId, List<ApiRequestParamDTO> paramDTOs) {
        if (paramDTOs != null && !paramDTOs.isEmpty()) {
            List<ApiRequestParam> params = paramDTOs.stream()
                    .map(dto -> {
                        ApiRequestParam param = beanConverter.convert(dto, ApiRequestParam.class);
                        param.setApiId(apiId);
                        return param;
                    })
                    .collect(Collectors.toList());
            paramRepository.saveAll(params);
        }
    }
}