package com.runner.entity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public abstract class BaseEntity {
    protected Integer id;
    protected LocalDateTime createTime;

    public BaseEntity(){
        createTime = LocalDateTime.now();
    }

    public String formatTime(LocalDateTime time){
        if(time == null) return null;
        return time.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}