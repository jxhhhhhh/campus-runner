package com.runner.dao;

import com.runner.config.DBConnectionPool;
import com.runner.entity.User;
import java.sql.*;

public class UserDAO extends BaseDAO<User> {
    public UserDAO(DBConnectionPool pool) { super(pool); }

    @Override
    public User mapRow(ResultSet rs) throws Exception {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setUsername(rs.getString("username"));
        u.setPassword(rs.getString("password"));
        u.setPhone(rs.getString("phone"));
        u.setCreateTime(rs.getTimestamp("create_time").toLocalDateTime());
        return u;
    }

    public boolean insert(User u) throws Exception {
        String sql = "INSERT INTO user(username,password,phone,create_time) VALUES(?,?,?,?)";
        Connection conn = getConn();
        PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        pstmt.setString(1, u.getUsername());
        pstmt.setString(2, u.getPassword());
        pstmt.setString(3, u.getPhone());
        pstmt.setTimestamp(4, Timestamp.valueOf(u.getCreateTime()));
        int affected = pstmt.executeUpdate();

        if (affected > 0) {
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) u.setId(rs.getInt(1));
            close(conn, pstmt, rs);
            return true;
        }
        close(conn, pstmt, null);
        return false;
    }

    public User findById(Integer id) throws Exception {
        String sql = "SELECT * FROM user WHERE id=?";
        Connection conn = getConn();
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setInt(1, id);
        ResultSet rs = pstmt.executeQuery();
        User u = rs.next() ? mapRow(rs) : null;
        close(conn, pstmt, rs);
        return u;
    }

    public User findByUsername(String username) throws Exception {
        String sql = "SELECT * FROM user WHERE username=?";
        Connection conn = getConn();
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setString(1, username);
        ResultSet rs = pstmt.executeQuery();
        User u = rs.next() ? mapRow(rs) : null;
        close(conn, pstmt, rs);
        return u;
    }

    public boolean update(User u) throws Exception {
        String sql = "UPDATE user SET phone=? WHERE id=?";
        Connection conn = getConn();
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setString(1, u.getPhone());
        pstmt.setInt(2, u.getId());
        int affected = pstmt.executeUpdate();
        close(conn, pstmt, null);
        return affected > 0;
    }
}