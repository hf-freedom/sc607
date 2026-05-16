package com.points.service;

import com.points.entity.PointsSettlement;
import com.points.entity.Task;
import com.points.entity.User;
import com.points.entity.UserTask;
import com.points.enums.TaskStatus;
import com.points.enums.UserTaskStatus;
import com.points.storage.InMemoryStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserTaskService {

    @Autowired
    private TaskService taskService;

    @Autowired
    private PointsService pointsService;

    public UserTask claimTask(String userId, String taskId) {
        Task task = taskService.getTaskById(taskId);
        if (task == null || task.getStatus() != TaskStatus.ACTIVE) {
            throw new RuntimeException("任务不可用");
        }

        User user = InMemoryStorage.USER_MAP.get(userId);
        if (user == null) {
            user = new User();
            user.setId(userId);
            user.setUsername("用户" + userId.substring(0, 4));
            user.setPointsBalance(0);
            user.setCreateTime(LocalDateTime.now());
            InMemoryStorage.USER_MAP.put(userId, user);
        }

        long todayCount = InMemoryStorage.getAllUserTasks().stream()
                .filter(ut -> ut.getUserId().equals(userId))
                .filter(ut -> ut.getTaskId().equals(taskId))
                .filter(ut -> ut.getClaimTime().toLocalDate().equals(LocalDate.now()))
                .count();

        if (task.getMaxDailyCount() != null && todayCount >= task.getMaxDailyCount()) {
            throw new RuntimeException("今日已达到领取次数上限");
        }

        long totalCount = InMemoryStorage.getAllUserTasks().stream()
                .filter(ut -> ut.getUserId().equals(userId))
                .filter(ut -> ut.getTaskId().equals(taskId))
                .count();

        if (task.getMaxTotalCount() != null && totalCount >= task.getMaxTotalCount()) {
            throw new RuntimeException("已达到总领取次数上限");
        }

        UserTask userTask = new UserTask();
        userTask.setId(UUID.randomUUID().toString());
        userTask.setUserId(userId);
        userTask.setTaskId(taskId);
        userTask.setStatus(UserTaskStatus.PENDING);
        userTask.setClaimTime(LocalDateTime.now());
        userTask.setExpireTime(task.getExpireTime() != null ? task.getExpireTime() : LocalDateTime.now().plusDays(7));
        userTask.setIsViolation(false);
        InMemoryStorage.USER_TASK_MAP.put(userTask.getId(), userTask);
        return userTask;
    }

    public UserTask completeTask(String userTaskId) {
        UserTask userTask = InMemoryStorage.USER_TASK_MAP.get(userTaskId);
        if (userTask == null) {
            throw new RuntimeException("任务记录不存在");
        }
        if (userTask.getStatus() != UserTaskStatus.PENDING) {
            throw new RuntimeException("任务状态不允许完成");
        }

        userTask.setStatus(UserTaskStatus.COMPLETED);
        userTask.setCompleteTime(LocalDateTime.now());

        Task task = taskService.getTaskById(userTask.getTaskId());
        PointsSettlement settlement = new PointsSettlement();
        settlement.setId(UUID.randomUUID().toString());
        settlement.setUserTaskId(userTaskId);
        settlement.setUserId(userTask.getUserId());
        settlement.setTaskId(userTask.getTaskId());
        settlement.setPoints(task.getPointsReward());
        settlement.setIsApproved(null);
        settlement.setCreateTime(LocalDateTime.now());
        InMemoryStorage.POINTS_SETTLEMENT_MAP.put(settlement.getId(), settlement);

        userTask.setStatus(UserTaskStatus.SETTLING);
        return userTask;
    }

    public List<UserTask> getUserTasksByUserId(String userId) {
        return InMemoryStorage.getAllUserTasks().stream()
                .filter(ut -> ut.getUserId().equals(userId))
                .collect(Collectors.toList());
    }

    public UserTask getUserTaskById(String id) {
        return InMemoryStorage.USER_TASK_MAP.get(id);
    }

    public List<UserTask> getAllUserTasks() {
        return InMemoryStorage.getAllUserTasks();
    }

    public UserTask markViolation(String userTaskId, String reason) {
        UserTask userTask = InMemoryStorage.USER_TASK_MAP.get(userTaskId);
        if (userTask == null) {
            throw new RuntimeException("任务记录不存在");
        }
        userTask.setIsViolation(true);
        userTask.setViolationReason(reason);

        if (userTask.getStatus() == UserTaskStatus.APPROVED) {
            Task task = taskService.getTaskById(userTask.getTaskId());
            pointsService.deductPoints(userTask.getUserId(), task.getPointsReward(), 
                    "违规扣回: " + reason, userTaskId);
        }

        return userTask;
    }
}
