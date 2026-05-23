package com.ruoyi.admission.domain;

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

    /** 学生状态（0未报名 1已报名 2已入学 9无效） */
    @Excel(name = "学生状态", readConverterExp = "0=未报名,1=已报名,2=已入学,9=无效")
    private String studentStatus;

    /** 注册来源 */
    @Excel(name = "注册来源")
    private String registerSource;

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
            .append("studentStatus", getStudentStatus())
            .append("registerSource", getRegisterSource())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
