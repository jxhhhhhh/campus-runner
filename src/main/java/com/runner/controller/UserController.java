package com.runner.controller;

import com.runner.service.ServiceFactory;
import com.runner.service.UserService;
import java.util.Map;

public class UserController {
    private final UserService service = ServiceFactory.getUserService();

    public Map<String, Object> register(Map<String, Object> params) {
        return service.register(params);
    }

    public Map<String, Object> login(Map<String, Object> params) {
        return service.login(params);
    }

    public Map<String, Object> getInfo(Integer userId) {
        return service.getById(userId);
    }

    public Map<String, Object> update(Integer userId, Map<String, Object> params) {
        return service.update(userId, params);
    }
}