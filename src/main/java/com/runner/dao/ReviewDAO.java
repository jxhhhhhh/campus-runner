package com.runner.dao;

import com.runner.config.DBConnectionPool;
import com.runner.entity.Review;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReviewDAO extends BaseDAO<Review> {
    public ReviewDAO(DBConnectionPool pool) { super(pool); }

    @Override
    public Review mapRow(ResultSet rs) throws Exception {
        Review r = new Review();
        r.setId(rs.getInt("id"));
        r.setOrderId(rs.getInt("order_id"));
        r.setUserId(rs.getInt("user_id"));
        r.setRating(rs.getInt("rating"));
        r.setComment(rs.getString("comment"));
        r.setCreateTime(rs.getTimestamp("create_time").toLocalDateTime());
        return r;
    }

    public boolean insert(Review r) throws Exception {
        String sql = "INSERT INTO review(order_id,user_id,rating,comment,create_time) VALUES(?,?,?,?,?)";
        Connection conn = getConn();
        PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        pstmt.setInt(1, r.getOrderId());
        pstmt.setInt(2, r.getUserId());
        pstmt.setInt(3, r.getRating());
        pstmt.setString(4, r.getComment());
        pstmt.setTimestamp(5, Timestamp.valueOf(r.getCreateTime()));
        int affected = pstmt.executeUpdate();

        if (affected > 0) {
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) r.setId(rs.getInt(1));
            close(conn, pstmt, rs);
            return true;
        }
        close(conn,pstmt,null);
        return false;
    }

    public Review findByOrderId(Integer orderId) throws Exception {
        String sql = "SELECT * FROM review WHERE order_id=?";
        Connection conn = getConn();
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setInt(1,orderId);
        ResultSet rs = pstmt.executeQuery();
        Review r = rs.next() ? mapRow(rs) : null;
        close(conn,pstmt,rs);
        return r;
    }

    public List<Review> findByUserId(Integer userId) throws Exception {
        List<Review> list = new ArrayList<>();
        String sql = "SELECT * FROM review WHERE user_id=? ORDER BY create_time DESC";
        Connection conn = getConn();
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setInt(1, userId);
        ResultSet rs = pstmt.executeQuery();
        while (rs.next()) list.add(mapRow(rs));
        close(conn,pstmt,rs);
        return list;
    }
}