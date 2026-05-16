package com.points.entity;

import lombok.Data;

import java.time.LocalDate;

@Data
public class DailyStatistics {
    private String id;
    private String userId;
    private LocalDate date;
    private Integer incomePoints;
    private Integer expensePoints;
    private Integer expiredPoints;
}
