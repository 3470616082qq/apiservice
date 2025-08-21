package com.example.service.dto.request;




import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ApiInfoRequestDTO {
    @NotNull(message = "所属分组ID不能为空")
    private Integer groupId;
    
    @NotBlank(message = "API名称不能为空")
    @Size(max = 100, message = "API名称长度不能超过100")
    private String apiName;
    
    private String annotation;
    
    @NotBlank(message = "请求URL不能为空")
    @Size(max = 255, message = "请求URL长度不能超过255")
    private String requestUrl;
    
    @NotBlank(message = "请求方法不能为空")
    private String requestMethod;
    
    private Integer sortOrder = 0;
    
    // 包含请求头列表
    private List<ApiRequestHeaderDTO> requestHeaders;
    
    // 包含请求参数列表
    private List<ApiRequestParamDTO> requestParams;
}