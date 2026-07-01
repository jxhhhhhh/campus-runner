package com.runner.dao;

import com.runner.config.DBConnectionPool;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public abstract class BaseDAO<T> {
    protected DBConnectionPool pool;

    public BaseDAO(DBConnectionPool pool) {
        this.pool = pool;
    }

    protected Connection getConn() throws InterruptedException {
        return pool.getConnection();
    }

    protected void close(Connection conn, PreparedStatement pstmt, ResultSet rs) {
        try { if (rs != null) rs.close(); } catch (SQLException ignored) {}
        try { if (pstmt != null) pstmt.close(); } catch (SQLException ignored) {}
        if (conn != null) pool.releaseConnection(conn);
    }

    public abstract T mapRow(ResultSet rs) throws Exception;
}