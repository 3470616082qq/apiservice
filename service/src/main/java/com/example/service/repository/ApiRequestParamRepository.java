package com.example.service.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.service.model.ApiRequestParam;

import java.util.List;

@Repository
public interface ApiRequestParamRepository extends JpaRepository<ApiRequestParam, Integer> {
    // 按API ID查询请求参数列表
    List<ApiRequestParam> findByApiIdOrderBySortOrderAsc(Integer apiId);
    
    // 批量删除指定API的请求参数
    void deleteByApiId(Integer apiId);
}