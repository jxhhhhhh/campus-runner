package com.runner.controller;

import com.runner.entity.Order;
import com.runner.service.OrderService;
import com.runner.service.ServiceFactory;
import java.util.List;
import java.util.Map;

public class OrderController {
    // 从 ServiceFactory 获取 OrderService 实例
    private final OrderService orderService = ServiceFactory.getOrderService();

    // 发布订单（和你 OrderService 里的 publish 方法对应）
    public Map<String, Object> publish(Map<String, Object> params) {
        return orderService.publish(params);
    }

    // 接单
    public Map<String, Object> accept(Integer orderId, Map<String, Object> params) {
        return orderService.accept(orderId, params);
    }

    // 完成订单
    public Map<String, Object> complete(Integer orderId) {
        return orderService.complete(orderId);
    }

    // 查询单个订单
    public Map<String, Object> getInfo(Integer orderId) {
        return orderService.getById(orderId);
    }

    // 查询用户发布的订单
    public Map<String, Object> getUserOrders(Integer userId) {
        return orderService.getUserOrders(userId);
    }

    // 查询跑腿者接的订单
    public Map<String, Object> getRunnerOrders(Integer runnerId) {
        return orderService.getRunnerOrders(runnerId);
    }

    // 查询待接订单列表
    public Map<String, Object> getPendingOrders() {
        return orderService.getPendingOrders();
    }
}