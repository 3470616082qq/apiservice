package com.example.service.model;

import lombok.Data;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import jakarta.persistence.Table;

@Data
@Entity
@Table(name = "api_request_header")
@DynamicInsert
@DynamicUpdate
public class ApiRequestHeader {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "api_id", nullable = false)
    private Integer apiId;

    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "api_id", insertable = false, updatable = false)
    private ApiInfo apiInfo;

    @Column(name = "header_key", nullable = false)
    private String headerKey;

    @Column(name = "header_value")
    private String headerValue;

    @Column(name = "required")
    private Boolean required = true;

    @Column(name = "sort_order")
    private Integer sortOrder = 0;
}
