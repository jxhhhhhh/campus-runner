package com.runner.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class Order extends BaseEntity {
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_ACCEPTED = "ACCEPTED";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_CANCELLED = "CANCELLED";

    private Integer userId;
    private Integer runnerId;
    private String title;
    private String description;
    private BigDecimal reward;
    private String status;
    private LocalDateTime completeTime;

    public Order() {}

    public Order(Integer userId, String title, String description, BigDecimal reward) {
        this.userId = userId;
        this.title = title;
        this.description = description;
        this.reward = reward;
        this.status = STATUS_PENDING;
    }

    public boolean canAccept() {
        return STATUS_PENDING.equals(status);
    }

    public boolean canComplete() {
        return STATUS_ACCEPTED.equals(status);
    }

    public boolean canCancel() {
        return STATUS_PENDING.equals(status) || STATUS_ACCEPTED.equals(status);
    }

    public void accept(Integer runnerId) {
        if (!canAccept()) throw new RuntimeException("订单状态为"+status+"，无法接单");
        this.runnerId = runnerId;
        this.status = STATUS_ACCEPTED;
    }

    public void complete() {
        if (!canComplete()) throw new RuntimeException("订单状态为"+status+"，无法完成");
        this.status = STATUS_COMPLETED;
        this.completeTime = LocalDateTime.now();
    }

    public void cancel() {
        if (!canCancel()) throw new RuntimeException("订单状态为"+status+"，无法取消");
        this.status = STATUS_CANCELLED;
    }

    public Map<String, Object> toDict() {
        Map<String, Object> map = new HashMap<>();
        map.put("id", id);
        map.put("userId", userId);
        map.put("runnerId", runnerId);
        map.put("title", title);
        map.put("description", description);
        map.put("reward", reward.doubleValue());
        map.put("status", status);
        map.put("createTime", formatTime(createTime));
        map.put("completeTime", completeTime != null ? formatTime(completeTime) : null);
        return map;
    }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public Integer getRunnerId() { return runnerId; }
    public void setRunnerId(Integer runnerId) { this.runnerId = runnerId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getReward() { return reward; }
    public void setReward(BigDecimal reward) { this.reward = reward; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCompleteTime() { return completeTime; }
    public void setCompleteTime(LocalDateTime completeTime) { this.completeTime = completeTime; }
}