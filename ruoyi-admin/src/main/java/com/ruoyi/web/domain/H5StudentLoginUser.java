package com.ruoyi.web.domain;

import java.io.Serializable;

public class H5StudentLoginUser implements Serializable
{
    private static final long serialVersionUID = 1L;

    private Long studentId;
    private String phone;
    private String token;
    private Long loginTime;
    private Long expireTime;

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public Long getLoginTime() { return loginTime; }
    public void setLoginTime(Long loginTime) { this.loginTime = loginTime; }
    public Long getExpireTime() { return expireTime; }
    public void setExpireTime(Long expireTime) { this.expireTime = expireTime; }
}
