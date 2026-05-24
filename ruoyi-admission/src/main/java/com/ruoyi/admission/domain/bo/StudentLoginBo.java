package com.ruoyi.admission.domain.bo;

/**
 * Student login request body.
 */
public class StudentLoginBo
{
    private String phone;

    private String password;

    public String getPhone()
    {
        return phone;
    }

    public void setPhone(String phone)
    {
        this.phone = phone;
    }

    public String getPassword()
    {
        return password;
    }

    public void setPassword(String password)
    {
        this.password = password;
    }
}
