package com.example.service.dto.request;


import jakarta.validation.constraints.NotBlank;
import lombok.Data;


@Data
public class ApiRequestParamDTO {
    @NotBlank(message = "参数名不能为空")
    private String fieldName;
    
    @NotBlank(message = "参数类型不能为空")
    private String type;
    
    private String description;
    
    private Boolean required = true;
    
    private Integer sortOrder = 0;
}
