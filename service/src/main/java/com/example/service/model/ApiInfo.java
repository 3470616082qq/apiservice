package com.example.service.model;

import lombok.Data;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "api_info")
@DynamicInsert
@DynamicUpdate
public class ApiInfo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "group_id", nullable = false)
    private Integer groupId;


    @ManyToOne

    @JoinColumn(name = "group_id", insertable = false, updatable = false)
    private ApiGroup apiGroup;

    @Column(name = "api_name", nullable = false)
    private String apiName;

    @Column(name = "annotation")
    private String annotation;

    @Column(name = "request_url", nullable = false)
    private String requestUrl;

    @Column(name = "request_method", nullable = false)
    private String requestMethod;

    @Column(name = "sort_order")
    private Integer sortOrder = 0;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "apiId", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ApiRequestHeader> requestHeaders = new ArrayList<>();

    @OneToMany(mappedBy = "apiId", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ApiRequestParam> requestParams = new ArrayList<>();

    @OneToMany(mappedBy = "apiId", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ApiResponseExample> responseExamples = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}