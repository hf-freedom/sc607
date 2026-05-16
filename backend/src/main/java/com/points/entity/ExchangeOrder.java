package com.points.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ExchangeOrder {
    private String id;
    private String userId;
    private String productId;
    private Integer pointsCost;
    private Integer quantity;
    private LocalDateTime createTime;
}
