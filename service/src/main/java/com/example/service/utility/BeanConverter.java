package com.example.service.utility;


import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 自定义Bean转换工具类，简化实体与DTO之间的转换
 */
@Component
public class BeanConverter {

    /**
     * 将源对象转换为目标类对象
     * @param source 源对象
     * @param targetClass 目标类
     * @return 转换后的目标对象
     */
    public <T, S> T convert(S source, Class<T> targetClass) {
        if (source == null) {
            return null;
        }
        try {
            T target = targetClass.getDeclaredConstructor().newInstance();
            BeanUtils.copyProperties(source, target);
            return target;
        } catch (Exception e) {
            throw new RuntimeException("对象转换失败: " + e.getMessage(), e);
        }
    }

    /**
     * 将源对象列表转换为目标类对象列表
     * @param sourceList 源对象列表
     * @param targetClass 目标类
     * @return 转换后的目标对象列表
     */
    public <T, S> List<T> convertList(List<S> sourceList, Class<T> targetClass) {
        if (sourceList == null) {
            return null;
        }
        return sourceList.stream()
                .map(source -> convert(source, targetClass))
                .collect(Collectors.toList());
    }
}
