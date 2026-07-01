package com.runner.entity;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.Map;

public class User extends BaseEntity{
    private String username;
    private String password;
    private String phone;

    public User(){}
    public User(String username,String password,String phone){
        this.username = username;
        this.password = password;
        this.phone = phone;
    }

    public static User createWithHash(String username,String pwdHash,String phone){
        return new User(username,pwdHash,phone);
    }

    public static String hashPassword(String pwd) throws Exception{
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] arr = md.digest(pwd.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for(byte b : arr) sb.append(String.format("%02x",b));
        return sb.toString();
    }

    public boolean verifyPwd(String raw) throws Exception{
        return hashPassword(raw).equals(password);
    }

    public Map<String,Object> toDict(){
        Map<String,Object> map = new HashMap<>();
        map.put("id",id);
        map.put("username",username);
        map.put("phone",phone);
        map.put("createTime",formatTime(createTime));
        return map;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}