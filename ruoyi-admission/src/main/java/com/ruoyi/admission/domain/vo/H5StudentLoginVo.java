package com.ruoyi.admission.domain.vo;

/**
 * H5 student login view object.
 */
public class H5StudentLoginVo
{
    private String token;

    private H5StudentProfileVo student;

    public String getToken()
    {
        return token;
    }

    public void setToken(String token)
    {
        this.token = token;
    }

    public H5StudentProfileVo getStudent()
    {
        return student;
    }

    public void setStudent(H5StudentProfileVo student)
    {
        this.student = student;
    }
}
