package com.points.entity;

import com.points.enums.UserTaskStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserTask {
    private String id;
    private String userId;
    private String taskId;
    private UserTaskStatus status;
    private LocalDateTime claimTime;
    private LocalDateTime completeTime;
    private LocalDateTime expireTime;
    private Boolean isViolation;
    private String violationReason;
}
