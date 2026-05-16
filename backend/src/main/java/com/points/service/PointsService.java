package com.points.service;

import com.points.entity.PointsRecord;
import com.points.entity.PointsSettlement;
import com.points.entity.User;
import com.points.entity.UserTask;
import com.points.enums.PointsRecordType;
import com.points.enums.UserTaskStatus;
import com.points.storage.InMemoryStorage;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PointsService {

    public PointsSettlement approveSettlement(String settlementId, String remark) {
        PointsSettlement settlement = InMemoryStorage.POINTS_SETTLEMENT_MAP.get(settlementId);
        if (settlement == null) {
            throw new RuntimeException("结算记录不存在");
        }
        if (settlement.getIsApproved() != null) {
            throw new RuntimeException("该结算已处理");
        }

        settlement.setIsApproved(true);
        settlement.setApproveRemark(remark);
        settlement.setApproveTime(LocalDateTime.now());

        addPoints(settlement.getUserId(), settlement.getPoints(), 
                "任务奖励: " + settlement.getTaskId(), settlement.getUserTaskId());

        UserTask userTask = InMemoryStorage.USER_TASK_MAP.get(settlement.getUserTaskId());
        if (userTask != null) {
            userTask.setStatus(UserTaskStatus.APPROVED);
        }

        return settlement;
    }

    public PointsSettlement rejectSettlement(String settlementId, String remark) {
        PointsSettlement settlement = InMemoryStorage.POINTS_SETTLEMENT_MAP.get(settlementId);
        if (settlement == null) {
            throw new RuntimeException("结算记录不存在");
        }
        if (settlement.getIsApproved() != null) {
            throw new RuntimeException("该结算已处理");
        }

        settlement.setIsApproved(false);
        settlement.setApproveRemark(remark);
        settlement.setApproveTime(LocalDateTime.now());

        UserTask userTask = InMemoryStorage.USER_TASK_MAP.get(settlement.getUserTaskId());
        if (userTask != null) {
            userTask.setStatus(UserTaskStatus.REJECTED);
        }

        return settlement;
    }

    public void addPoints(String userId, Integer points, String description, String relatedId) {
        User user = InMemoryStorage.USER_MAP.get(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        int balanceBefore = user.getPointsBalance();
        user.setPointsBalance(balanceBefore + points);

        PointsRecord record = new PointsRecord();
        record.setId(UUID.randomUUID().toString());
        record.setUserId(userId);
        record.setRelatedId(relatedId);
        record.setType(PointsRecordType.INCOME);
        record.setPoints(points);
        record.setBalanceBefore(balanceBefore);
        record.setBalanceAfter(user.getPointsBalance());
        record.setDescription(description);
        record.setCreateTime(LocalDateTime.now());
        InMemoryStorage.POINTS_RECORD_MAP.put(record.getId(), record);
    }

    public void deductPoints(String userId, Integer points, String description, String relatedId) {
        User user = InMemoryStorage.USER_MAP.get(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        int balanceBefore = user.getPointsBalance();
        user.setPointsBalance(Math.max(0, balanceBefore - points));

        PointsRecord record = new PointsRecord();
        record.setId(UUID.randomUUID().toString());
        record.setUserId(userId);
        record.setRelatedId(relatedId);
        record.setType(PointsRecordType.DEDUCT);
        record.setPoints(points);
        record.setBalanceBefore(balanceBefore);
        record.setBalanceAfter(user.getPointsBalance());
        record.setDescription(description);
        record.setCreateTime(LocalDateTime.now());
        InMemoryStorage.POINTS_RECORD_MAP.put(record.getId(), record);
    }

    public void expensePoints(String userId, Integer points, String description, String relatedId) {
        User user = InMemoryStorage.USER_MAP.get(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (user.getPointsBalance() < points) {
            throw new RuntimeException("积分余额不足");
        }

        int balanceBefore = user.getPointsBalance();
        user.setPointsBalance(balanceBefore - points);

        PointsRecord record = new PointsRecord();
        record.setId(UUID.randomUUID().toString());
        record.setUserId(userId);
        record.setRelatedId(relatedId);
        record.setType(PointsRecordType.EXPENSE);
        record.setPoints(points);
        record.setBalanceBefore(balanceBefore);
        record.setBalanceAfter(user.getPointsBalance());
        record.setDescription(description);
        record.setCreateTime(LocalDateTime.now());
        InMemoryStorage.POINTS_RECORD_MAP.put(record.getId(), record);
    }

    public User getUserById(String userId) {
        return InMemoryStorage.USER_MAP.get(userId);
    }

    public List<User> getAllUsers() {
        return InMemoryStorage.getAllUsers();
    }

    public List<PointsRecord> getPointsRecordsByUserId(String userId) {
        return InMemoryStorage.getAllPointsRecords().stream()
                .filter(r -> r.getUserId().equals(userId))
                .collect(Collectors.toList());
    }

    public List<PointsSettlement> getAllSettlements() {
        return InMemoryStorage.getAllPointsSettlements();
    }

    public List<PointsRecord> getAllPointsRecords() {
        return InMemoryStorage.getAllPointsRecords();
    }
}
