package com.points.controller;

import com.points.common.Result;
import com.points.entity.UserTask;
import com.points.service.UserTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user-tasks")
public class UserTaskController {

    @Autowired
    private UserTaskService userTaskService;

    @PostMapping("/claim")
    public Result<UserTask> claimTask(@RequestBody Map<String, String> params) {
        String userId = params.get("userId");
        String taskId = params.get("taskId");
        return Result.success(userTaskService.claimTask(userId, taskId));
    }

    @PutMapping("/{id}/complete")
    public Result<UserTask> completeTask(@PathVariable String id) {
        return Result.success(userTaskService.completeTask(id));
    }

    @GetMapping("/user/{userId}")
    public Result<List<UserTask>> getUserTasksByUserId(@PathVariable String userId) {
        return Result.success(userTaskService.getUserTasksByUserId(userId));
    }

    @GetMapping("/{id}")
    public Result<UserTask> getUserTaskById(@PathVariable String id) {
        return Result.success(userTaskService.getUserTaskById(id));
    }

    @GetMapping
    public Result<List<UserTask>> getAllUserTasks() {
        return Result.success(userTaskService.getAllUserTasks());
    }

    @PutMapping("/{id}/violation")
    public Result<UserTask> markViolation(@PathVariable String id, @RequestBody Map<String, String> params) {
        String reason = params.get("reason");
        return Result.success(userTaskService.markViolation(id, reason));
    }
}
