package com.runner.service;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

import com.runner.dao.DAOFactory;
import com.runner.dao.UserDAO;
import com.runner.entity.User;

public class UserService {

    private final UserDAO userDAO = DAOFactory.getUserDAO();
    private final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{3,20}$");

    public Map<String, Object> register(Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            String username = ((String) params.get("username")).trim();
            String password = (String) params.get("password");
            String phone = params.get("phone") != null ? ((String) params.get("phone")).trim() : null;

            // 验证用户名格式
            if (!USERNAME_PATTERN.matcher(username).matches()) {
                result.put("success", false);
                result.put("message", "用户名格式错误，必须是3-20位字母、数字或下划线");
                return result;
            }

            // 验证密码强度
            if (password.length() < 6 || !password.matches(".*[a-zA-Z].*") || !password.matches(".*[0-9].*")) {
                result.put("success", false);
                result.put("message", "密码强度不足，必须至少6位，包含字母和数字");
                return result;
            }

            // 检查用户名是否存在
            if (userDAO.findByUsername(username) != null) {
                result.put("success", false);
                result.put("message", "用户名已存在");
                return result;
            }

            // 创建用户
            String hashPwd = User.hashPassword(password);
            User user = new User(username, hashPwd, phone);
            if (userDAO.insert(user)) {
                result.put("success", true);
                result.put("message", "注册成功");
                result.put("user", user.toDict());
            } else {
                result.put("success", false);
                result.put("message", "注册失败，数据库错误");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "注册异常：" + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> login(Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            String username = ((String) params.get("username")).trim();
            String password = (String) params.get("password");

            User user = userDAO.findByUsername(username);
            if (user == null || !user.verifyPwd(password)) {
                result.put("success", false);
                result.put("message", "用户名或密码错误");
                return result;
            }

            result.put("success", true);
            result.put("message", "登录成功");
            result.put("user", user.toDict());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "登录异常：" + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> getById(Integer id) {
        Map<String, Object> result = new HashMap<>();
        try {
            User user = userDAO.findById(id);
            if (user == null) {
                result.put("success", false);
                result.put("message", "用户不存在");
                return result;
            }
            result.put("success", true);
            result.put("user", user.toDict());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询异常：" + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> update(Integer userId, Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            User user = userDAO.findById(userId);
            if (user == null) {
                result.put("success", false);
                result.put("message", "用户不存在");
                return result;
            }

            if (params.containsKey("phone")) {
                String phone = ((String) params.get("phone")).trim();
                user.setPhone(phone.isEmpty() ? null : phone);
                if (userDAO.update(user)) {
                    result.put("success", true);
                    result.put("user", user.toDict());
                } else {
                    result.put("success", false);
                    result.put("message", "更新失败");
                }
            } else {
                result.put("success", true);
                result.put("user", user.toDict());
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "更新异常：" + e.getMessage());
        }
        return result;
    }
}
