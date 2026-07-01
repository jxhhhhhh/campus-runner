package com.runner.service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.runner.dao.DAOFactory;
import com.runner.dao.OrderDAO;
import com.runner.dao.UserDAO;
import com.runner.entity.Order;
import com.runner.entity.User;

public class OrderService {

    private final OrderDAO orderDAO = DAOFactory.getOrderDAO();
    private final UserDAO userDAO = DAOFactory.getUserDAO();

    public Map<String, Object> publish(Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            Integer userId = (Integer) params.get("user_id");
            String title = ((String) params.get("title")).trim();
            String description = params.get("description") != null ? ((String) params.get("description")).trim() : "";
            BigDecimal reward = new BigDecimal(params.get("reward").toString());

            // 验证用户存在
            User user = userDAO.findById(userId);
            if (user == null) {
                result.put("success", false);
                result.put("message", "用户不存在");
                return result;
            }

            // 验证标题
            if (title.length() < 2 || title.length() > 50) {
                result.put("success", false);
                result.put("message", "订单标题必须是2-50个字符");
                return result;
            }

            // 验证赏金
            if (reward.compareTo(BigDecimal.ZERO) <= 0 || reward.compareTo(new BigDecimal(1000)) > 0) {
                result.put("success", false);
                result.put("message", "赏金必须在0.01-1000元之间");
                return result;
            }

            Order order = new Order(userId, title, description, reward);
            if (orderDAO.insert(order)) {
                result.put("success", true);
                result.put("message", "发布成功，订单ID：" + order.getId());
                result.put("order", order.toDict());
            } else {
                result.put("success", false);
                result.put("message", "发布订单失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "发布异常：" + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> accept(Integer orderId, Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            Integer runnerId = (Integer) params.get("runner_id");

            Order order = orderDAO.findById(orderId);
            if (order == null) {
                result.put("success", false);
                result.put("message", "订单不存在");
                return result;
            }

            if (!order.canAccept()) {
                result.put("success", false);
                result.put("message", "订单状态为" + order.getStatus() + "，无法接单");
                return result;
            }

            User runner = userDAO.findById(runnerId);
            if (runner == null) {
                result.put("success", false);
                result.put("message", "接单用户不存在");
                return result;
            }

            if (order.getUserId().equals(runnerId)) {
                result.put("success", false);
                result.put("message", "不能接自己发布的订单");
                return result;
            }

            order.accept(runnerId);
            if (orderDAO.update(order)) {
                result.put("success", true);
                result.put("message", "接单成功！订单ID：" + orderId);
                result.put("order", order.toDict());
            } else {
                result.put("success", false);
                result.put("message", "接单失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "接单异常：" + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> complete(Integer orderId) {
        Map<String, Object> result = new HashMap<>();
        try {
            Order order = orderDAO.findById(orderId);
            if (order == null) {
                result.put("success", false);
                result.put("message", "订单不存在");
                return result;
            }

            if (!order.canComplete()) {
                result.put("success", false);
                result.put("message", "订单状态为" + order.getStatus() + "，无法完成");
                return result;
            }

            order.complete();
            if (orderDAO.update(order)) {
                result.put("success", true);
                result.put("message", "订单已完成！订单ID：" + orderId);
                result.put("order", order.toDict());
            } else {
                result.put("success", false);
                result.put("message", "完成订单失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "完成异常：" + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> getById(Integer id) {
        Map<String, Object> result = new HashMap<>();
        try {
            Order order = orderDAO.findById(id);
            if (order == null) {
                result.put("success", false);
                result.put("message", "订单不存在");
                return result;
            }
            result.put("success", true);
            result.put("order", order.toDict());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询异常：" + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> getUserOrders(Integer userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            User user = userDAO.findById(userId);
            if (user == null) {
                result.put("success", false);
                result.put("message", "用户不存在");
                return result;
            }
            List<Order> orders = orderDAO.findByUserId(userId);
            result.put("success", true);
            result.put("orders", orders.stream().map(Order::toDict).collect(Collectors.toList()));
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询异常：" + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> getRunnerOrders(Integer runnerId) {
        Map<String, Object> result = new HashMap<>();
        try {
            User runner = userDAO.findById(runnerId);
            if (runner == null) {
                result.put("success", false);
                result.put("message", "跑腿者不存在");
                return result;
            }
            List<Order> orders = orderDAO.findByRunnerId(runnerId);
            result.put("success", true);
            result.put("orders", orders.stream().map(Order::toDict).collect(Collectors.toList()));
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询异常：" + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> getPendingOrders() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Order> orders = orderDAO.findByStatus(Order.STATUS_PENDING);
            result.put("success", true);
            result.put("orders", orders.stream().map(Order::toDict).collect(Collectors.toList()));
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询异常：" + e.getMessage());
        }
        return result;
    }
}
