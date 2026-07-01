package com.runner;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

import com.runner.config.DBConnectionPool;
import com.runner.config.DatabaseConfig;
import com.runner.controller.OrderController;
import com.runner.controller.ReviewController;
import com.runner.controller.UserController;
import com.runner.dao.DAOFactory;

public class RunnerApplication {

    private static Scanner scanner = new Scanner(System.in);
    private static UserController userController;
    private static OrderController orderController;
    private static ReviewController reviewController;
    private static Integer currentUserId = null;
    private static String currentUsername = null;

    public static void main(String[] args) {
        // 初始化系统
        DatabaseConfig config = new DatabaseConfig();
        DBConnectionPool pool = DBConnectionPool.getInstance(config);
        DAOFactory.init(pool);
        
        // 在DAOFactory初始化之后再创建控制器
        userController = new UserController();
        orderController = new OrderController();
        reviewController = new ReviewController();
        
        System.out.println("✅ 校园跑腿系统启动成功！\n");

        // 主菜单循环
        while (true) {
            showMainMenu();
            int choice = getIntInput("请选择操作：");
            
            switch (choice) {
                case 1:
                    registerUser();
                    break;
                case 2:
                    loginUser();
                    break;
                case 3:
                    if (currentUserId != null) {
                        publishOrder();
                    } else {
                        System.out.println("⚠️ 请先登录！");
                    }
                    break;
                case 4:
                    if (currentUserId != null) {
                        acceptOrder();
                    } else {
                        System.out.println("⚠️ 请先登录！");
                    }
                    break;
                case 5:
                    if (currentUserId != null) {
                        completeOrder();
                    } else {
                        System.out.println("⚠️ 请先登录！");
                    }
                    break;
                case 6:
                    if (currentUserId != null) {
                        publishReview();
                    } else {
                        System.out.println("⚠️ 请先登录！");
                    }
                    break;
                case 7:
                    viewDatabase();
                    break;
                case 8:
                    testCoreFlow();
                    break;
                case 9:
                    System.out.println("\n👋 再见！");
                    scanner.close();
                    return;
                default:
                    System.out.println("⚠️ 无效选项，请重新输入！");
            }
            System.out.println();
        }
    }

    // 显示主菜单
    private static void showMainMenu() {
        System.out.println("==================================");
        System.out.println("       校园跑腿系统");
        System.out.println("==================================");
        if (currentUserId != null) {
            System.out.println("当前用户：" + currentUsername + " (ID: " + currentUserId + ")");
        } else {
            System.out.println("当前用户：未登录");
        }
        System.out.println("----------------------------------");
        System.out.println("1. 用户注册");
        System.out.println("2. 用户登录");
        System.out.println("3. 发布订单");
        System.out.println("4. 接单");
        System.out.println("5. 完成订单");
        System.out.println("6. 发布评价");
        System.out.println("7. 查看数据库");
        System.out.println("8. 自动测试流程");
        System.out.println("9. 退出");
        System.out.println("==================================");
    }

    // 用户注册
    private static void registerUser() {
        System.out.println("\n--- 用户注册 ---");
        String username = getStringInput("请输入用户名：");
        String password = getStringInput("请输入密码：");
        String phone = getStringInput("请输入手机号：");

        Map<String, Object> params = new HashMap<>();
        params.put("username", username);
        params.put("password", password);
        params.put("phone", phone);

        Map<String, Object> result = userController.register(params);
        System.out.println(result.get("message"));
    }

    // 用户登录
    private static void loginUser() {
        System.out.println("\n--- 用户登录 ---");
        String username = getStringInput("请输入用户名：");
        String password = getStringInput("请输入密码：");

        Map<String, Object> params = new HashMap<>();
        params.put("username", username);
        params.put("password", password);

        Map<String, Object> result = userController.login(params);
        System.out.println(result.get("message"));
        
        if (result.get("success").equals(true)) {
            Map<String, Object> user = (Map) result.get("user");
            currentUserId = (Integer) user.get("id");
            currentUsername = username;
        }
    }

    // 发布订单
    private static void publishOrder() {
        System.out.println("\n--- 发布订单 ---");
        String title = getStringInput("请输入订单标题：");
        String description = getStringInput("请输入订单描述：");
        double reward = getDoubleInput("请输入佣金：");

        Map<String, Object> params = new HashMap<>();
        params.put("user_id", currentUserId);
        params.put("title", title);
        params.put("description", description);
        params.put("reward", reward);

        Map<String, Object> result = orderController.publish(params);
        System.out.println(result.get("message"));
    }

    // 接单
    private static void acceptOrder() {
        System.out.println("\n--- 接单 ---");
        int orderId = getIntInput("请输入订单ID：");

        Map<String, Object> params = new HashMap<>();
        params.put("runner_id", currentUserId);

        Map<String, Object> result = orderController.accept(orderId, params);
        System.out.println(result.get("message"));
    }

    // 完成订单
    private static void completeOrder() {
        System.out.println("\n--- 完成订单 ---");
        int orderId = getIntInput("请输入订单ID：");

        Map<String, Object> result = orderController.complete(orderId);
        System.out.println(result.get("message"));
    }

    // 发布评价
    private static void publishReview() {
        System.out.println("\n--- 发布评价 ---");
        int orderId = getIntInput("请输入订单ID：");
        int rating = getIntInput("请输入评分(1-5)：");
        String comment = getStringInput("请输入评价内容：");

        Map<String, Object> params = new HashMap<>();
        params.put("order_id", orderId);
        params.put("user_id", currentUserId);
        params.put("rating", rating);
        params.put("comment", comment);

        Map<String, Object> result = reviewController.publish(params);
        System.out.println(result.get("message"));
    }

    // 查看数据库（提示用户使用SQLyog）
    private static void viewDatabase() {
        System.out.println("\n--- 查看数据库 ---");
        System.out.println("请使用SQLyog连接数据库查看详细数据：");
        System.out.println("1. 打开SQLyog");
        System.out.println("2. 连接到localhost:3306");
        System.out.println("3. 选择campus_runner数据库");
        System.out.println("4. 执行以下SQL查询：");
        System.out.println("   SELECT * FROM user;");
        System.out.println("   SELECT * FROM `order`;");
        System.out.println("   SELECT * FROM review;");
    }

    // 获取字符串输入
    private static String getStringInput(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        // 如果输入为空，继续等待
        while (input.isEmpty()) {
            input = scanner.nextLine().trim();
        }
        return input;
    }

    // 获取整数输入
    private static int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine().trim();
                // 跳过空输入
                while (input.isEmpty()) {
                    input = scanner.nextLine().trim();
                }
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("⚠️ 请输入有效数字！");
            }
        }
    }

    // 获取双精度输入
    private static double getDoubleInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine().trim();
                // 跳过空输入
                while (input.isEmpty()) {
                    input = scanner.nextLine().trim();
                }
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("⚠️ 请输入有效数字！");
            }
        }
    }

    // 测试完整核心流程：注册→发单→接单→完成→评价
    private static void testCoreFlow() {
        System.out.println("\n--- 自动测试流程 ---");
        System.out.println("=== 测试核心流程 ===");

        // 1. 用户注册（使用时间戳确保用户名唯一）
        String timestamp = String.valueOf(System.currentTimeMillis()).substring(8);
        String user1Name = "user_" + timestamp + "_a";
        String user2Name = "user_" + timestamp + "_b";

        System.out.println("\n========== 1. 用户注册 ==========");
        Map<String, Object> user1Params = new HashMap<>();
        user1Params.put("username", user1Name);
        user1Params.put("password", "Zhang123");
        user1Params.put("phone", "13800138001");
        Map<String, Object> user1Result = userController.register(user1Params);
        System.out.println("用户" + user1Name + "注册：" + user1Result.get("message"));
        Integer userId1 = user1Result.get("success").equals(true) ? (Integer) ((Map) user1Result.get("user")).get("id") : null;

        Map<String, Object> user2Params = new HashMap<>();
        user2Params.put("username", user2Name);
        user2Params.put("password", "Li123456");
        user2Params.put("phone", "13900139002");
        Map<String, Object> user2Result = userController.register(user2Params);
        System.out.println("用户" + user2Name + "注册：" + user2Result.get("message"));
        Integer userId2 = user2Result.get("success").equals(true) ? (Integer) ((Map) user2Result.get("user")).get("id") : null;

        if (userId1 == null || userId2 == null) {
            return;
        }

        // 2. 用户登录
        System.out.println("\n========== 2. 用户登录 ==========");
        Map<String, Object> login1Params = new HashMap<>();
        login1Params.put("username", user1Name);
        login1Params.put("password", "Zhang123");
        Map<String, Object> login1Result = userController.login(login1Params);
        System.out.println("用户" + user1Name + "登录：" + login1Result.get("message"));

        Map<String, Object> login2Params = new HashMap<>();
        login2Params.put("username", user2Name);
        login2Params.put("password", "Li123456");
        Map<String, Object> login2Result = userController.login(login2Params);
        System.out.println("用户" + user2Name + "登录：" + login2Result.get("message"));

        // 测试登录失败场景
        Map<String, Object> loginFailParams = new HashMap<>();
        loginFailParams.put("username", user1Name);
        loginFailParams.put("password", "wrongpwd");
        Map<String, Object> loginFailResult = userController.login(loginFailParams);
        System.out.println("错误密码登录：" + loginFailResult.get("message"));

        // 3. 张三发布订单
        System.out.println("\n========== 3. 发布订单 ==========");
        Map<String, Object> orderParams = new HashMap<>();
        orderParams.put("user_id", userId1);
        orderParams.put("title", "取快递");
        orderParams.put("description", "北门中通快递，单号7312345678901");
        orderParams.put("reward", 10.0);
        Map<String, Object> orderResult = orderController.publish(orderParams);
        System.out.println("发布订单：" + orderResult.get("message"));
        Integer orderId = orderResult.get("success").equals(true) ? (Integer) ((Map) orderResult.get("order")).get("id") : null;

        if (orderId == null) {
            return;
        }

        // 4. 李四接单
        System.out.println("\n========== 4. 接单 ==========");
        Map<String, Object> acceptParams = new HashMap<>();
        acceptParams.put("runner_id", userId2);
        Map<String, Object> acceptResult = orderController.accept(orderId, acceptParams);
        System.out.println("李四接单：" + acceptResult.get("message"));

        // 5. 完成订单
        System.out.println("\n========== 5. 完成订单 ==========");
        Map<String, Object> completeResult = orderController.complete(orderId);
        System.out.println("完成订单：" + completeResult.get("message"));

        // 6. 张三评价
        System.out.println("\n========== 6. 发布评价 ==========");
        Map<String, Object> reviewParams = new HashMap<>();
        reviewParams.put("order_id", orderId);
        reviewParams.put("user_id", userId1);
        reviewParams.put("rating", 5);
        reviewParams.put("comment", "服务非常好，速度很快！");
        Map<String, Object> reviewResult = reviewController.publish(reviewParams);
        System.out.println("发布评价：" + reviewResult.get("message"));

        System.out.println("\n🎉 核心流程测试完成！");
    }
}
