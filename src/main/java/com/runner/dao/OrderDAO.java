package com.runner.dao;

import com.runner.config.DBConnectionPool;
import com.runner.entity.Order;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO extends BaseDAO<Order> {
    public OrderDAO(DBConnectionPool pool) { super(pool); }

    @Override
    public Order mapRow(ResultSet rs) throws Exception {
        Order o = new Order();
        o.setId(rs.getInt("id"));
        o.setUserId(rs.getInt("user_id"));
        o.setRunnerId(rs.getObject("runner_id") == null ? null : rs.getInt("runner_id"));
        o.setTitle(rs.getString("title"));
        o.setDescription(rs.getString("description"));
        o.setReward(rs.getBigDecimal("reward"));
        o.setStatus(rs.getString("status"));
        o.setCreateTime(rs.getTimestamp("create_time").toLocalDateTime());
        Timestamp ct = rs.getTimestamp("complete_time");
        if (ct != null) o.setCompleteTime(ct.toLocalDateTime());
        return o;
    }

    public boolean insert(Order o) throws Exception {
        String sql = "INSERT INTO `order`(user_id,title,description,reward,status,create_time) VALUES(?,?,?,?,?,?)";
        Connection conn = getConn();
        PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        pstmt.setInt(1, o.getUserId());
        pstmt.setString(2, o.getTitle());
        pstmt.setString(3, o.getDescription());
        pstmt.setBigDecimal(4, o.getReward());
        pstmt.setString(5, o.getStatus());
        pstmt.setTimestamp(6, Timestamp.valueOf(o.getCreateTime()));
        int affected = pstmt.executeUpdate();

        if (affected > 0) {
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) o.setId(rs.getInt(1));
            close(conn, pstmt, rs);
            return true;
        }
        close(conn,pstmt,null);
        return false;
    }

    public Order findById(Integer id) throws Exception {
        String sql = "SELECT * FROM `order` WHERE id=?";
        Connection conn = getConn();
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setInt(1,id);
        ResultSet rs = pstmt.executeQuery();
        Order o = rs.next() ? mapRow(rs) : null;
        close(conn,pstmt,rs);
        return o;
    }

    public boolean update(Order o) throws Exception {
        String sql = "UPDATE `order` SET runner_id=?,status=?,complete_time=? WHERE id=?";
        Connection conn = getConn();
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setObject(1, o.getRunnerId());
        pstmt.setString(2, o.getStatus());
        pstmt.setObject(3, o.getCompleteTime() == null ? null : Timestamp.valueOf(o.getCompleteTime()));
        pstmt.setInt(4, o.getId());
        int affected = pstmt.executeUpdate();
        close(conn,pstmt,null);
        return affected > 0;
    }

    public List<Order> findByUserId(Integer userId) throws Exception {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT * FROM `order` WHERE user_id=? ORDER BY create_time DESC";
        Connection conn = getConn();
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setInt(1, userId);
        ResultSet rs = pstmt.executeQuery();
        while (rs.next()) list.add(mapRow(rs));
        close(conn,pstmt,rs);
        return list;
    }

    public List<Order> findByRunnerId(Integer runnerId) throws Exception {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT * FROM `order` WHERE runner_id=? ORDER BY create_time DESC";
        Connection conn = getConn();
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setInt(1, runnerId);
        ResultSet rs = pstmt.executeQuery();
        while (rs.next()) list.add(mapRow(rs));
        close(conn,pstmt,rs);
        return list;
    }

    public List<Order> findByStatus(String status) throws Exception {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT * FROM `order` WHERE status=? ORDER BY create_time DESC";
        Connection conn = getConn();
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setString(1, status);
        ResultSet rs = pstmt.executeQuery();
        while (rs.next()) list.add(mapRow(rs));
        close(conn,pstmt,rs);
        return list;
    }
}