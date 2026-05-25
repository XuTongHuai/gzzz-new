package com.ruoyi.admission.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 招生学生对象 adm_student
 */
public class AdmStudent extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 学生ID */
    private Long studentId;

    /** 学生姓名 */
    @Excel(name = "学生姓名")
    private String studentName;

    /** 手机号 */
    @Excel(name = "手机号")
    private String phone;

    /** 身份证号 */
    @Excel(name = "身份证号")
    private String idCard;

    /** 中考分数 */
    @Excel(name = "中考分数")
    private Integer examScore;

    /** 所在区县 */
    @Excel(name = "所在区县")
    private String district;

    /** 毕业学校 */
    @Excel(name = "毕业学校")
    private String graduateSchool;

    /** 家长电话 */
    @Excel(name = "家长电话")
    private String parentPhone;

    /** 绑定介绍人ID */
    @Excel(name = "绑定介绍人ID")
    private Long referrerId;

    /** 介绍人名称 */
    @Excel(name = "介绍人名称")
    private String referrerName;

    /** 学生状态（0未报名 1已报名 2已入学 9无效） */
    @Excel(name = "学生状态", readConverterExp = "0=未报名,1=已报名,2=已入学,9=无效")
    private String studentStatus;

    /** 注册来源 */
    @Excel(name = "注册来源")
    private String registerSource;

    /** 学生端密码哈希 */
    @JsonIgnore
    private String passwordHash;

    /** 学生端登录状态（0正常 1禁用） */
    @Excel(name = "登录状态", readConverterExp = "0=正常,1=禁用")
    private String loginStatus;

    /** 最后登录时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "最后登录时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date lastLoginTime;

    /** 密码更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date pwdUpdateTime;

    public Long getStudentId()
    {
        return studentId;
    }

    public void setStudentId(Long studentId)
    {
        this.studentId = studentId;
    }

    public String getStudentName()
    {
        return studentName;
    }

    public void setStudentName(String studentName)
    {
        this.studentName = studentName;
    }

    public String getPhone()
    {
        return phone;
    }

    public void setPhone(String phone)
    {
        this.phone = phone;
    }

    public String getIdCard()
    {
        return idCard;
    }

    public void setIdCard(String idCard)
    {
        this.idCard = idCard;
    }

    public Integer getExamScore()
    {
        return examScore;
    }

    public void setExamScore(Integer examScore)
    {
        this.examScore = examScore;
    }

    public String getDistrict()
    {
        return district;
    }

    public void setDistrict(String district)
    {
        this.district = district;
    }

    public String getGraduateSchool()
    {
        return graduateSchool;
    }

    public void setGraduateSchool(String graduateSchool)
    {
        this.graduateSchool = graduateSchool;
    }

    public String getParentPhone()
    {
        return parentPhone;
    }

    public void setParentPhone(String parentPhone)
    {
        this.parentPhone = parentPhone;
    }

    public Long getReferrerId()
    {
        return referrerId;
    }

    public void setReferrerId(Long referrerId)
    {
        this.referrerId = referrerId;
    }

    public String getReferrerName()
    {
        return referrerName;
    }

    public void setReferrerName(String referrerName)
    {
        this.referrerName = referrerName;
    }

    public String getStudentStatus()
    {
        return studentStatus;
    }

    public void setStudentStatus(String studentStatus)
    {
        this.studentStatus = studentStatus;
    }

    public String getRegisterSource()
    {
        return registerSource;
    }

    public void setRegisterSource(String registerSource)
    {
        this.registerSource = registerSource;
    }

    public String getPasswordHash()
    {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash)
    {
        this.passwordHash = passwordHash;
    }

    public String getLoginStatus()
    {
        return loginStatus;
    }

    public void setLoginStatus(String loginStatus)
    {
        this.loginStatus = loginStatus;
    }

    public Date getLastLoginTime()
    {
        return lastLoginTime;
    }

    public void setLastLoginTime(Date lastLoginTime)
    {
        this.lastLoginTime = lastLoginTime;
    }

    public Date getPwdUpdateTime()
    {
        return pwdUpdateTime;
    }

    public void setPwdUpdateTime(Date pwdUpdateTime)
    {
        this.pwdUpdateTime = pwdUpdateTime;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("studentId", getStudentId())
            .append("studentName", getStudentName())
            .append("phone", getPhone())
            .append("idCard", getIdCard())
            .append("examScore", getExamScore())
            .append("district", getDistrict())
            .append("graduateSchool", getGraduateSchool())
            .append("parentPhone", getParentPhone())
            .append("referrerId", getReferrerId())
            .append("referrerName", getReferrerName())
            .append("studentStatus", getStudentStatus())
            .append("registerSource", getRegisterSource())
            .append("loginStatus", getLoginStatus())
            .append("lastLoginTime", getLastLoginTime())
            .append("pwdUpdateTime", getPwdUpdateTime())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
