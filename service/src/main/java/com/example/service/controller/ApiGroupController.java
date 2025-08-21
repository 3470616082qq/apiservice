package com.example.service.controller;


import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.service.dto.request.ApiGroupRequestDTO;
import com.example.service.dto.response.ApiGroupResponseDTO;
import com.example.service.service.ApiGroupService;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/groups")
@RequiredArgsConstructor
@Api(tags = "API分组管理")
public class ApiGroupController {

    private final ApiGroupService apiGroupService;

    @GetMapping
    @ApiOperation("获取所有API分组")
    public ResponseEntity<List<ApiGroupResponseDTO>> getAllGroups() {
        return ResponseEntity.ok(apiGroupService.getAllGroups());
    }

    @GetMapping("/{id}")
    @ApiOperation("根据ID获取API分组")
    public ResponseEntity<ApiGroupResponseDTO> getGroupById(@PathVariable Integer id) {
        return ResponseEntity.ok(apiGroupService.getGroupById(id));
    }

    @PostMapping
    @ApiOperation("创建新的API分组")
    public ResponseEntity<ApiGroupResponseDTO> createGroup(@Valid @RequestBody ApiGroupRequestDTO requestDTO) {
        ApiGroupResponseDTO created = apiGroupService.createGroup(requestDTO);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @ApiOperation("更新API分组")
    public ResponseEntity<ApiGroupResponseDTO> updateGroup(
            @PathVariable Integer id, 
            @Valid @RequestBody ApiGroupRequestDTO requestDTO) {
        return ResponseEntity.ok(apiGroupService.updateGroup(id, requestDTO));
    }

    @DeleteMapping("/{id}")
    @ApiOperation("删除API分组")
    public ResponseEntity<Void> deleteGroup(@PathVariable Integer id) {
        apiGroupService.deleteGroup(id);
        return ResponseEntity.noContent().build();
    }
}