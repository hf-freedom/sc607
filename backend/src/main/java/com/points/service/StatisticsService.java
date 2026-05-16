package com.points.service;

import com.points.entity.DailyStatistics;
import com.points.enums.PointsRecordType;
import com.points.storage.InMemoryStorage;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class StatisticsService {

    public void generateDailyStatistics(LocalDate date) {
        Map<String, List<com.points.entity.PointsRecord>> userRecords = 
                InMemoryStorage.getAllPointsRecords().stream()
                .filter(r -> r.getCreateTime().toLocalDate().equals(date))
                .collect(Collectors.groupingBy(com.points.entity.PointsRecord::getUserId));

        for (Map.Entry<String, List<com.points.entity.PointsRecord>> entry : userRecords.entrySet()) {
            String userId = entry.getKey();
            List<com.points.entity.PointsRecord> records = entry.getValue();

            int income = records.stream()
                    .filter(r -> r.getType() == PointsRecordType.INCOME)
                    .mapToInt(com.points.entity.PointsRecord::getPoints)
                    .sum();

            int expense = records.stream()
                    .filter(r -> r.getType() == PointsRecordType.EXPENSE)
                    .mapToInt(com.points.entity.PointsRecord::getPoints)
                    .sum();

            int expired = records.stream()
                    .filter(r -> r.getType() == PointsRecordType.EXPIRED)
                    .mapToInt(com.points.entity.PointsRecord::getPoints)
                    .sum();

            DailyStatistics stats = new DailyStatistics();
            stats.setId(UUID.randomUUID().toString());
            stats.setUserId(userId);
            stats.setDate(date);
            stats.setIncomePoints(income);
            stats.setExpensePoints(expense);
            stats.setExpiredPoints(expired);
            InMemoryStorage.DAILY_STATISTICS_MAP.put(stats.getId(), stats);
        }
    }

    public List<DailyStatistics> getDailyStatisticsByUserId(String userId) {
        return InMemoryStorage.getAllDailyStatistics().stream()
                .filter(s -> s.getUserId().equals(userId))
                .collect(Collectors.toList());
    }

    public List<DailyStatistics> getAllDailyStatistics() {
        return InMemoryStorage.getAllDailyStatistics();
    }

    public Map<String, Object> getTaskConversionRate() {
        long totalClaimed = InMemoryStorage.getAllUserTasks().size();
        long totalCompleted = InMemoryStorage.getAllUserTasks().stream()
                .filter(ut -> ut.getCompleteTime() != null)
                .count();
        long totalApproved = InMemoryStorage.getAllUserTasks().stream()
                .filter(ut -> ut.getStatus() == com.points.enums.UserTaskStatus.APPROVED)
                .count();

        Map<String, Object> result = new java.util.HashMap<>();
        result.put("totalClaimed", totalClaimed);
        result.put("totalCompleted", totalCompleted);
        result.put("totalApproved", totalApproved);
        result.put("completionRate", totalClaimed > 0 ? (double) totalCompleted / totalClaimed : 0);
        result.put("approvalRate", totalCompleted > 0 ? (double) totalApproved / totalCompleted : 0);
        return result;
    }

    public List<Map<String, Object>> getAbnormalPointsRecords() {
        return InMemoryStorage.getAllPointsRecords().stream()
                .filter(r -> r.getType() == PointsRecordType.DEDUCT)
                .map(r -> {
                    Map<String, Object> map = new java.util.HashMap<>();
                    map.put("id", r.getId());
                    map.put("userId", r.getUserId());
                    map.put("points", r.getPoints());
                    map.put("description", r.getDescription());
                    map.put("createTime", r.getCreateTime());
                    return map;
                })
                .collect(Collectors.toList());
    }
}
