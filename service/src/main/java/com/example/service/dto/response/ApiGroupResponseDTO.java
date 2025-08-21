package com.example.service.dto.response;



import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ApiGroupResponseDTO {
    private Integer id;
    private String groupName;
    private String description;
    private Integer sortOrder;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}