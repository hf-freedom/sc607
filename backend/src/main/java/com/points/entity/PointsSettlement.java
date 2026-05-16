package com.points.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PointsSettlement {
    private String id;
    private String userTaskId;
    private String userId;
    private String taskId;
    private Integer points;
    private Boolean isApproved;
    private String approveRemark;
    private LocalDateTime createTime;
    private LocalDateTime approveTime;
}
