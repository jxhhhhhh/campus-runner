package com.runner.dao;

import com.runner.config.DBConnectionPool;

public class DAOFactory {
    private static UserDAO userDAO;
    private static OrderDAO orderDAO;
    private static ReviewDAO reviewDAO;

    public static void init(DBConnectionPool pool) {
        userDAO = new UserDAO(pool);
        orderDAO = new OrderDAO(pool);
        reviewDAO = new ReviewDAO(pool);
    }

    public static UserDAO getUserDAO() { return userDAO; }
    public static OrderDAO getOrderDAO() { return orderDAO; }
    public static ReviewDAO getReviewDAO() { return reviewDAO; }
}