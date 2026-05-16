package com.points.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Product {
    private String id;
    private String name;
    private String description;
    private Integer pointsCost;
    private Integer stock;
    private Integer lockedStock;
    private LocalDateTime createTime;
}
