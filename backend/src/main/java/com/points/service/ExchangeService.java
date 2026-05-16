package com.points.service;

import com.points.entity.ExchangeOrder;
import com.points.entity.Product;
import com.points.entity.User;
import com.points.storage.InMemoryStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ExchangeService {

    @Autowired
    private ProductService productService;

    @Autowired
    private PointsService pointsService;

    public ExchangeOrder exchangeProduct(String userId, String productId, int quantity) {
        User user = InMemoryStorage.USER_MAP.get(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        Product product = productService.getProductById(productId);
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }

        int totalCost = product.getPointsCost() * quantity;
        if (user.getPointsBalance() < totalCost) {
            throw new RuntimeException("积分余额不足");
        }

        if (!productService.lockStock(productId, quantity)) {
            throw new RuntimeException("库存不足");
        }

        try {
            pointsService.expensePoints(userId, totalCost, 
                    "兑换商品: " + product.getName(), null);

            ExchangeOrder order = new ExchangeOrder();
            order.setId(UUID.randomUUID().toString());
            order.setUserId(userId);
            order.setProductId(productId);
            order.setPointsCost(totalCost);
            order.setQuantity(quantity);
            order.setCreateTime(LocalDateTime.now());
            InMemoryStorage.EXCHANGE_ORDER_MAP.put(order.getId(), order);

            productService.confirmStock(productId, quantity);

            return order;
        } catch (Exception e) {
            productService.unlockStock(productId, quantity);
            throw e;
        }
    }

    public List<ExchangeOrder> getExchangeOrdersByUserId(String userId) {
        return InMemoryStorage.getAllExchangeOrders().stream()
                .filter(o -> o.getUserId().equals(userId))
                .collect(java.util.stream.Collectors.toList());
    }

    public List<ExchangeOrder> getAllExchangeOrders() {
        return InMemoryStorage.getAllExchangeOrders();
    }
}
