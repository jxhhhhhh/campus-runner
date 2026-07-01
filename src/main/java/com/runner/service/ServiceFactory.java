package com.runner.service;

public class ServiceFactory {
    private static final UserService userService = new UserService();
    private static final OrderService orderService = new OrderService();
    private static final ReviewService reviewService = new ReviewService();

    public static UserService getUserService() { return userService; }
    public static OrderService getOrderService() { return orderService; }
    public static ReviewService getReviewService() { return reviewService; }
}