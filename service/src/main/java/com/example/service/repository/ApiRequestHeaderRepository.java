package com.example.service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.service.model.ApiRequestHeader;

import java.util.List;

@Repository
public interface ApiRequestHeaderRepository extends JpaRepository<ApiRequestHeader, Integer> {
    // 按API ID查询请求头列表
    List<ApiRequestHeader> findByApiIdOrderBySortOrderAsc(Integer apiId);
    
    // 批量删除指定API的请求头
    void deleteByApiId(Integer apiId);
}
