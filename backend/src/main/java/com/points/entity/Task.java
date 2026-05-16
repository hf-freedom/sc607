package com.points.entity;

import com.points.enums.TaskStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Task {
    private String id;
    private String name;
    private String description;
    private Integer pointsReward;
    private Integer maxDailyCount;
    private Integer maxTotalCount;
    private TaskStatus status;
    private LocalDateTime expireTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
