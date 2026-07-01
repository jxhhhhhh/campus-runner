package com.runner.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.concurrent.LinkedBlockingQueue;

public class DBConnectionPool {
    private static DBConnectionPool instance;
    private final LinkedBlockingQueue<Connection> pool;
    private final DatabaseConfig config;

    private DBConnectionPool(DatabaseConfig config){
        this.config = config;
        this.pool = new LinkedBlockingQueue<>(config.getPoolSize());
        initPool();
    }

    public static synchronized DBConnectionPool getInstance(DatabaseConfig config){
        if(instance == null){
            instance = new DBConnectionPool(config);
        }
        return instance;
    }

    private void initPool(){
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            String url = String.format("jdbc:mysql://%s:%d/%s?useSSL=false&serverTimezone=Asia/Shanghai",
                    config.getHost(),config.getPort(),config.getDatabase());
            for(int i=0;i<config.getPoolSize();i++){
                Connection conn = DriverManager.getConnection(url,config.getUser(),config.getPassword());
                pool.offer(conn);
            }
            System.out.println("✅ 数据库连接池初始化成功");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public Connection getConnection() throws InterruptedException {
        return pool.take();
    }

    public void releaseConnection(Connection conn){
        if(conn != null) pool.offer(conn);
    }
}