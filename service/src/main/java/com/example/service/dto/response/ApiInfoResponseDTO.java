package com.example.service.dto.response;


import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

import com.example.service.dto.request.ApiRequestHeaderDTO;
import com.example.service.dto.request.ApiRequestParamDTO;

@Data
public class ApiInfoResponseDTO {
    private Integer id;
    private Integer groupId;
    private String groupName; // 冗余分组名称，方便前端展示
    private String apiName;
    private String annotation;
    private String requestUrl;
    private String requestMethod;
    private Integer sortOrder;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // 包含请求头列表
    private List<ApiRequestHeaderDTO> requestHeaders;
    
    // 包含请求参数列表
    private List<ApiRequestParamDTO> requestParams;
}