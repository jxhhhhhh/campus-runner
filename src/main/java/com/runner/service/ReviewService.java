package com.runner.service;

import com.runner.dao.DAOFactory;
import com.runner.dao.OrderDAO;
import com.runner.dao.ReviewDAO;
import com.runner.dao.UserDAO;
import com.runner.entity.Order;
import com.runner.entity.Review;
import com.runner.entity.User;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ReviewService {

    private final ReviewDAO reviewDAO = DAOFactory.getReviewDAO();
    private final OrderDAO orderDAO = DAOFactory.getOrderDAO();
    private final UserDAO userDAO = DAOFactory.getUserDAO();

    public Map<String, Object> publish(Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            Integer orderId = (Integer) params.get("order_id");
            Integer userId = (Integer) params.get("user_id");
            Integer rating = (Integer) params.get("rating");
            String comment = params.get("comment") != null ? ((String) params.get("comment")).trim() : null;

            Order order = orderDAO.findById(orderId);
            if (order == null) {
                result.put("success", false);
                result.put("message", "订单不存在");
                return result;
            }

            if (!Order.STATUS_COMPLETED.equals(order.getStatus())) {
                result.put("success", false);
                result.put("message", "订单未完成，无法评价");
                return result;
            }

            User user = userDAO.findById(userId);
            if (user == null) {
                result.put("success", false);
                result.put("message", "用户不存在");
                return result;
            }

            if (!order.getUserId().equals(userId)) {
                result.put("success", false);
                result.put("message", "只能评价自己发布的订单");
                return result;
            }

            if (rating < Review.MIN_RATING || rating > Review.MAX_RATING) {
                result.put("success", false);
                result.put("message", "评分必须在1-5之间");
                return result;
            }

            if (reviewDAO.findByOrderId(orderId) != null) {
                result.put("success", false);
                result.put("message", "已评价过该订单，无法重复评价");
                return result;
            }

            Review review = new Review(orderId, userId, rating, comment);
            if (reviewDAO.insert(review)) {
                result.put("success", true);
                result.put("message", "评价发布成功！");
                result.put("review", review.toDict());
            } else {
                result.put("success", false);
                result.put("message", "发布评价失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "评价异常：" + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> getByOrderId(Integer orderId) {
        Map<String, Object> result = new HashMap<>();
        try {
            Order order = orderDAO.findById(orderId);
            if (order == null) {
                result.put("success", false);
                result.put("message", "订单不存在");
                return result;
            }
            Review review = reviewDAO.findByOrderId(orderId);
            if (review == null) {
                result.put("success", false);
                result.put("message", "该订单暂无评价");
                return result;
            }
            result.put("success", true);
            result.put("review", review.toDict());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询异常：" + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> getUserReviews(Integer userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            User user = userDAO.findById(userId);
            if (user == null) {
                result.put("success", false);
                result.put("message", "用户不存在");
                return result;
            }
            List<Review> reviews = reviewDAO.findByUserId(userId);
            result.put("success", true);
            result.put("reviews", reviews.stream().map(Review::toDict).collect(Collectors.toList()));
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询异常：" + e.getMessage());
        }
        return result;
    }
}
