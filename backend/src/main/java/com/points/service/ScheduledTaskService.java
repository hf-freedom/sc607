package com.points.service;

import com.points.entity.UserTask;
import com.points.enums.UserTaskStatus;
import com.points.storage.InMemoryStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class ScheduledTaskService {

    @Autowired
    private StatisticsService statisticsService;

    @Scheduled(cron = "0 0 1 * * ?")
    public void expireUserTasks() {
        LocalDateTime now = LocalDateTime.now();
        for (UserTask userTask : InMemoryStorage.getAllUserTasks()) {
            if ((userTask.getStatus() == UserTaskStatus.PENDING || 
                 userTask.getStatus() == UserTaskStatus.COMPLETED) &&
                userTask.getExpireTime() != null && 
                userTask.getExpireTime().isBefore(now)) {
                userTask.setStatus(UserTaskStatus.EXPIRED);
            }
        }
    }

    @Scheduled(cron = "0 0 2 * * ?")
    public void generateDailyStatistics() {
        statisticsService.generateDailyStatistics(LocalDate.now().minusDays(1));
    }
}
