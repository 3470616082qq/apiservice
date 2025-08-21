package com.example.service.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.service.model.ApiGroup;

import java.util.List;

@Repository
public interface ApiGroupRepository extends JpaRepository<ApiGroup, Integer> {
    // 按排序号升序查询所有分组
    List<ApiGroup> findAllByOrderBySortOrderAsc();
    
    // 检查分组名称是否已存在
    boolean existsByGroupName(String groupName);
}