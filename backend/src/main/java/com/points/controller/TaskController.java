package com.points.controller;

import com.points.common.Result;
import com.points.entity.Task;
import com.points.enums.TaskStatus;
import com.points.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    @Autowired
    private TaskService taskService;

    @PostMapping
    public Result<Task> createTask(@RequestBody Task task) {
        return Result.success(taskService.createTask(task));
    }

    @PutMapping("/{id}")
    public Result<Task> updateTask(@PathVariable String id, @RequestBody Task task) {
        Task updated = taskService.updateTask(id, task);
        if (updated == null) {
            return Result.error("任务不存在");
        }
        return Result.success(updated);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteTask(@PathVariable String id) {
        if (taskService.deleteTask(id)) {
            return Result.success();
        }
        return Result.error("任务不存在");
    }

    @GetMapping("/{id}")
    public Result<Task> getTaskById(@PathVariable String id) {
        return Result.success(taskService.getTaskById(id));
    }

    @GetMapping
    public Result<List<Task>> getAllTasks() {
        return Result.success(taskService.getAllTasks());
    }

    @GetMapping("/active")
    public Result<List<Task>> getActiveTasks() {
        return Result.success(taskService.getActiveTasks());
    }

    @PutMapping("/{id}/status")
    public Result<Task> updateTaskStatus(@PathVariable String id, @RequestBody Map<String, String> params) {
        TaskStatus status = TaskStatus.valueOf(params.get("status"));
        return Result.success(taskService.updateTaskStatus(id, status));
    }
}
