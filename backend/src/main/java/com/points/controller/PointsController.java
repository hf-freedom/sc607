package com.points.controller;

import com.points.common.Result;
import com.points.entity.PointsRecord;
import com.points.entity.PointsSettlement;
import com.points.entity.User;
import com.points.service.PointsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/points")
public class PointsController {

    @Autowired
    private PointsService pointsService;

    @PutMapping("/settlements/{id}/approve")
    public Result<PointsSettlement> approveSettlement(@PathVariable String id, @RequestBody(required = false) Map<String, String> params) {
        String remark = params != null ? params.get("remark") : null;
        return Result.success(pointsService.approveSettlement(id, remark));
    }

    @PutMapping("/settlements/{id}/reject")
    public Result<PointsSettlement> rejectSettlement(@PathVariable String id, @RequestBody(required = false) Map<String, String> params) {
        String remark = params != null ? params.get("remark") : null;
        return Result.success(pointsService.rejectSettlement(id, remark));
    }

    @GetMapping("/settlements")
    public Result<List<PointsSettlement>> getAllSettlements() {
        return Result.success(pointsService.getAllSettlements());
    }

    @GetMapping("/users/{userId}")
    public Result<User> getUserById(@PathVariable String userId) {
        return Result.success(pointsService.getUserById(userId));
    }

    @GetMapping("/users")
    public Result<List<User>> getAllUsers() {
        return Result.success(pointsService.getAllUsers());
    }

    @GetMapping("/records/user/{userId}")
    public Result<List<PointsRecord>> getPointsRecordsByUserId(@PathVariable String userId) {
        return Result.success(pointsService.getPointsRecordsByUserId(userId));
    }

    @GetMapping("/records")
    public Result<List<PointsRecord>> getAllPointsRecords() {
        return Result.success(pointsService.getAllPointsRecords());
    }
}
