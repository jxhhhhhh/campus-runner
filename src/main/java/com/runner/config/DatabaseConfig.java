package com.runner.config;

public class DatabaseConfig {
    private String host = "localhost";
    private String database = "campus_runner";
    private String user = "root";
    private String password = "123456"; // 改成你自己的MySQL密码
    private int port = 3306;
    private int poolSize = 5;

    public String getHost() { return host; }
    public void setHost(String host) { this.host = host; }
    public String getDatabase() { return database; }
    public void setDatabase(String database) { this.database = database; }
    public String getUser() { return user; }
    public void setUser(String user) { this.user = user; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public int getPort() { return port; }
    public void setPort(int port) { this.port = port; }
    public int getPoolSize() { return poolSize; }
    public void setPoolSize(int poolSize) { this.poolSize = poolSize; }
}