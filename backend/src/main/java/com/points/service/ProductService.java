package com.points.service;

import com.points.entity.Product;
import com.points.storage.InMemoryStorage;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ProductService {

    public Product createProduct(Product product) {
        product.setId(UUID.randomUUID().toString());
        product.setLockedStock(0);
        product.setCreateTime(LocalDateTime.now());
        InMemoryStorage.PRODUCT_MAP.put(product.getId(), product);
        return product;
    }

    public Product updateProduct(String id, Product product) {
        Product existing = InMemoryStorage.PRODUCT_MAP.get(id);
        if (existing == null) {
            return null;
        }
        existing.setName(product.getName());
        existing.setDescription(product.getDescription());
        existing.setPointsCost(product.getPointsCost());
        existing.setStock(product.getStock());
        return existing;
    }

    public boolean deleteProduct(String id) {
        return InMemoryStorage.PRODUCT_MAP.remove(id) != null;
    }

    public Product getProductById(String id) {
        return InMemoryStorage.PRODUCT_MAP.get(id);
    }

    public List<Product> getAllProducts() {
        return InMemoryStorage.getAllProducts();
    }

    public boolean lockStock(String productId, int quantity) {
        Product product = InMemoryStorage.PRODUCT_MAP.get(productId);
        if (product == null) {
            return false;
        }
        int availableStock = product.getStock() - product.getLockedStock();
        if (availableStock < quantity) {
            return false;
        }
        product.setLockedStock(product.getLockedStock() + quantity);
        return true;
    }

    public void unlockStock(String productId, int quantity) {
        Product product = InMemoryStorage.PRODUCT_MAP.get(productId);
        if (product != null) {
            product.setLockedStock(Math.max(0, product.getLockedStock() - quantity));
        }
    }

    public void confirmStock(String productId, int quantity) {
        Product product = InMemoryStorage.PRODUCT_MAP.get(productId);
        if (product != null) {
            product.setLockedStock(product.getLockedStock() - quantity);
            product.setStock(product.getStock() - quantity);
        }
    }
}
