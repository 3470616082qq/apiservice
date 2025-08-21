package com.example.service.dto.request;



import jakarta.validation.constraints.NotBlank;
import lombok.Data;


@Data
public class ApiRequestHeaderDTO {
    @NotBlank(message = "请求头键不能为空")
    private String headerKey;
    
    private String headerValue;
    
    private Boolean required = true;
    
    private Integer sortOrder = 0;
}