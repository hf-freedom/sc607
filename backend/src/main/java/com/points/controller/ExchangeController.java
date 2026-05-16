package com.points.controller;

import com.points.common.Result;
import com.points.entity.ExchangeOrder;
import com.points.service.ExchangeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/exchange")
public class ExchangeController {

    @Autowired
    private ExchangeService exchangeService;

    @PostMapping
    public Result<ExchangeOrder> exchangeProduct(@RequestBody Map<String, Object> params) {
        String userId = (String) params.get("userId");
        String productId = (String) params.get("productId");
        int quantity = params.get("quantity") != null ? ((Number) params.get("quantity")).intValue() : 1;
        return Result.success(exchangeService.exchangeProduct(userId, productId, quantity));
    }

    @GetMapping("/user/{userId}")
    public Result<List<ExchangeOrder>> getExchangeOrdersByUserId(@PathVariable String userId) {
        return Result.success(exchangeService.getExchangeOrdersByUserId(userId));
    }

    @GetMapping
    public Result<List<ExchangeOrder>> getAllExchangeOrders() {
        return Result.success(exchangeService.getAllExchangeOrders());
    }
}
