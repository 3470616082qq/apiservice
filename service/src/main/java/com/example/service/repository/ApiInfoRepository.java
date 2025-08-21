package com.example.service.repository;




import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.service.model.ApiInfo;

import java.util.List;

@Repository
public interface ApiInfoRepository extends JpaRepository<ApiInfo, Integer> {
    // 按分组ID查询API列表，按排序号升序
    List<ApiInfo> findByGroupIdOrderBySortOrderAsc(Integer groupId);
    
    // 检查分组下是否有API
    boolean existsByGroupId(Integer groupId);
}