package com.example.service.controller;




import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.service.dto.request.ApiInfoRequestDTO;
import com.example.service.dto.response.ApiInfoResponseDTO;
import com.example.service.service.ApiInfoService;

import java.util.List;

@RestController
@RequestMapping("/api/infos")
@RequiredArgsConstructor
@Api(tags = "API信息管理")
public class ApiInfoController {

    private final ApiInfoService apiInfoService;

    @GetMapping
    @ApiOperation("获取所有API信息")
    public ResponseEntity<List<ApiInfoResponseDTO>> getAllApis() {
        return ResponseEntity.ok(apiInfoService.getAllApis());
    }

    @GetMapping("/{id}")
    @ApiOperation("根据ID获取API信息")
    public ResponseEntity<ApiInfoResponseDTO> getApiById(@PathVariable Integer id) {
        return ResponseEntity.ok(apiInfoService.getApiById(id));
    }

    @GetMapping("/group/{groupId}")
    @ApiOperation("根据分组ID获取API列表")
    public ResponseEntity<List<ApiInfoResponseDTO>> getApisByGroupId(@PathVariable Integer groupId) {
        return ResponseEntity.ok(apiInfoService.getApisByGroupId(groupId));
    }

    @PostMapping
    @ApiOperation("创建新的API")
    public ResponseEntity<ApiInfoResponseDTO> createApi(@Valid @RequestBody ApiInfoRequestDTO requestDTO) {
        ApiInfoResponseDTO created = apiInfoService.createApi(requestDTO);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @ApiOperation("更新API信息")
    public ResponseEntity<ApiInfoResponseDTO> updateApi(
            @PathVariable Integer id, 
            @Valid @RequestBody ApiInfoRequestDTO requestDTO) {
        return ResponseEntity.ok(apiInfoService.updateApi(id, requestDTO));
    }

    @DeleteMapping("/{id}")
    @ApiOperation("删除API")
    public ResponseEntity<Void> deleteApi(@PathVariable Integer id) {
        apiInfoService.deleteApi(id);
        return ResponseEntity.noContent().build();
    }
}