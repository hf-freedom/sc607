package com.points.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class User {
    private String id;
    private String username;
    private Integer pointsBalance;
    private LocalDateTime createTime;
}
