package com.points.storage;

import com.points.entity.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryStorage {
    public static final Map<String, Task> TASK_MAP = new ConcurrentHashMap<>();
    public static final Map<String, UserTask> USER_TASK_MAP = new ConcurrentHashMap<>();
    public static final Map<String, User> USER_MAP = new ConcurrentHashMap<>();
    public static final Map<String, PointsRecord> POINTS_RECORD_MAP = new ConcurrentHashMap<>();
    public static final Map<String, PointsSettlement> POINTS_SETTLEMENT_MAP = new ConcurrentHashMap<>();
    public static final Map<String, Product> PRODUCT_MAP = new ConcurrentHashMap<>();
    public static final Map<String, ExchangeOrder> EXCHANGE_ORDER_MAP = new ConcurrentHashMap<>();
    public static final Map<String, DailyStatistics> DAILY_STATISTICS_MAP = new ConcurrentHashMap<>();

    public static List<Task> getAllTasks() {
        return new ArrayList<>(TASK_MAP.values());
    }

    public static List<UserTask> getAllUserTasks() {
        return new ArrayList<>(USER_TASK_MAP.values());
    }

    public static List<User> getAllUsers() {
        return new ArrayList<>(USER_MAP.values());
    }

    public static List<PointsRecord> getAllPointsRecords() {
        return new ArrayList<>(POINTS_RECORD_MAP.values());
    }

    public static List<PointsSettlement> getAllPointsSettlements() {
        return new ArrayList<>(POINTS_SETTLEMENT_MAP.values());
    }

    public static List<Product> getAllProducts() {
        return new ArrayList<>(PRODUCT_MAP.values());
    }

    public static List<ExchangeOrder> getAllExchangeOrders() {
        return new ArrayList<>(EXCHANGE_ORDER_MAP.values());
    }

    public static List<DailyStatistics> getAllDailyStatistics() {
        return new ArrayList<>(DAILY_STATISTICS_MAP.values());
    }
}
