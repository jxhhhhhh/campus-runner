package com.runner.controller;

import com.runner.service.ServiceFactory;
import com.runner.service.ReviewService;
import java.util.Map;

public class ReviewController {
    private final ReviewService service = ServiceFactory.getReviewService();

    public Map<String, Object> publish(Map<String, Object> params) {
        return service.publish(params);
    }

    public Map<String, Object> getByOrder(Integer orderId) {
        return service.getByOrderId(orderId);
    }

    public Map<String, Object> getUserReviews(Integer userId) {
        return service.getUserReviews(userId);
    }
}