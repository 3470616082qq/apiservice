package com.example.service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ApiGroupRequestDTO {

    @NotBlank(message = "分组名称不能为空")

    @Size(max = 100, message = "分组名称长度不能超过100")
    private String groupName;

    private String description;

    private Integer sortOrder = 0;
}