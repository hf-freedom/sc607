package com.points.controller;

import com.points.common.Result;
import com.points.entity.DailyStatistics;
import com.points.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @GetMapping("/daily/user/{userId}")
    public Result<List<DailyStatistics>> getDailyStatisticsByUserId(@PathVariable String userId) {
        return Result.success(statisticsService.getDailyStatisticsByUserId(userId));
    }

    @GetMapping("/daily")
    public Result<List<DailyStatistics>> getAllDailyStatistics() {
        return Result.success(statisticsService.getAllDailyStatistics());
    }

    @GetMapping("/conversion")
    public Result<Map<String, Object>> getTaskConversionRate() {
        return Result.success(statisticsService.getTaskConversionRate());
    }

    @GetMapping("/abnormal")
    public Result<List<Map<String, Object>>> getAbnormalPointsRecords() {
        return Result.success(statisticsService.getAbnormalPointsRecords());
    }
}
