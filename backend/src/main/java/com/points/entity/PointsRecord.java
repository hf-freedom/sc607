package com.points.entity;

import com.points.enums.PointsRecordType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PointsRecord {
    private String id;
    private String userId;
    private String relatedId;
    private PointsRecordType type;
    private Integer points;
    private Integer balanceBefore;
    private Integer balanceAfter;
    private String description;
    private LocalDateTime createTime;
}
