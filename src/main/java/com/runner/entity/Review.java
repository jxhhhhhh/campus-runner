package com.runner.entity;

import java.util.HashMap;
import java.util.Map;

public class Review extends BaseEntity {

    public static final int MIN_RATING = 1;
    public static final int MAX_RATING = 5;

    private Integer orderId;
    private Integer userId;
    private Integer rating;
    private String comment;

    public Review() {
    }

    public static boolean isValidRating(Integer rating) {
        return rating != null && rating >= MIN_RATING && rating <= MAX_RATING;
    }

    public Review(Integer orderId, Integer userId, Integer rating, String comment) {
        if (rating < MIN_RATING || rating > MAX_RATING) {
            throw new IllegalArgumentException("评分必须在1-5之间");
        }
        this.orderId = orderId;
        this.userId = userId;
        this.rating = rating;
        this.comment = comment;
    }

    public String getRatingText() {
        return switch (rating) {
            case 1 ->
                "极差";
            case 2 ->
                "较差";
            case 3 ->
                "一般";
            case 4 ->
                "良好";
            case 5 ->
                "优秀";
            default ->
                "未知";
        };
    }

    public Map<String, Object> toDict() {
        Map<String, Object> map = new HashMap<>();
        map.put("id", id);
        map.put("orderId", orderId);
        map.put("userId", userId);
        map.put("rating", rating);
        map.put("ratingText", getRatingText());
        map.put("comment", comment);
        map.put("createTime", formatTime(createTime));
        return map;
    }

    public Integer getOrderId() {
        return orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
