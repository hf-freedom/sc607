package com.points.service;

import com.points.entity.Task;
import com.points.entity.UserTask;
import com.points.enums.TaskStatus;
import com.points.enums.UserTaskStatus;
import com.points.storage.InMemoryStorage;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class TaskService {

    public Task createTask(Task task) {
        task.setId(UUID.randomUUID().toString());
        task.setStatus(TaskStatus.ACTIVE);
        task.setCreateTime(LocalDateTime.now());
        task.setUpdateTime(LocalDateTime.now());
        InMemoryStorage.TASK_MAP.put(task.getId(), task);
        return task;
    }

    public Task updateTask(String id, Task task) {
        Task existing = InMemoryStorage.TASK_MAP.get(id);
        if (existing == null) {
            return null;
        }
        existing.setName(task.getName());
        existing.setDescription(task.getDescription());
        existing.setPointsReward(task.getPointsReward());
        existing.setMaxDailyCount(task.getMaxDailyCount());
        existing.setMaxTotalCount(task.getMaxTotalCount());
        existing.setExpireTime(task.getExpireTime());
        existing.setUpdateTime(LocalDateTime.now());
        return existing;
    }

    public boolean deleteTask(String id) {
        return InMemoryStorage.TASK_MAP.remove(id) != null;
    }

    public Task getTaskById(String id) {
        return InMemoryStorage.TASK_MAP.get(id);
    }

    public List<Task> getAllTasks() {
        return InMemoryStorage.getAllTasks();
    }

    public List<Task> getActiveTasks() {
        return InMemoryStorage.getAllTasks().stream()
                .filter(task -> task.getStatus() == TaskStatus.ACTIVE)
                .collect(Collectors.toList());
    }

    public Task updateTaskStatus(String id, TaskStatus status) {
        Task task = InMemoryStorage.TASK_MAP.get(id);
        if (task == null) {
            return null;
        }
        task.setStatus(status);
        task.setUpdateTime(LocalDateTime.now());
        return task;
    }
}
