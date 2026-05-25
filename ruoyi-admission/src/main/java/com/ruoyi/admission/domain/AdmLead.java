package com.ruoyi.admission.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 招生报名线索对象 adm_lead
 */
public class AdmLead extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 线索ID */
    private Long leadId;

    /** 学生ID */
    @Excel(name = "学生ID")
    private Long studentId;

    /** 学生姓名 */
    @Excel(name = "学生姓名")
    private String studentName;

    /** 介绍人ID */
    @Excel(name = "介绍人ID")
    private Long referrerId;

    /** 介绍人名称 */
    @Excel(name = "介绍人名称")
    private String referrerName;

    /** 报名学校ID */
    @Excel(name = "报名学校ID")
    private Long schoolId;

    /** 学校名称 */
    @Excel(name = "学校名称")
    private String schoolName;

    /** 线索状态（1已报名 2已推送 3已入学 4已结算 9无效） */
    @Excel(name = "线索状态", readConverterExp = "1=已报名,2=已推送,3=已入学,4=已结算,9=无效")
    private String leadStatus;

    /** 报名时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "报名时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date applyTime;

    /** 推送时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "推送时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date pushTime;

    /** 入学确认时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "入学确认时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date enrollTime;

    public Long getLeadId()
    {
        return leadId;
    }

    public void setLeadId(Long leadId)
    {
        this.leadId = leadId;
    }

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

    public Long getSchoolId()
    {
        return schoolId;
    }

    public void setSchoolId(Long schoolId)
    {
        this.schoolId = schoolId;
    }

    public String getSchoolName()
    {
        return schoolName;
    }

    public void setSchoolName(String schoolName)
    {
        this.schoolName = schoolName;
    }

    public String getLeadStatus()
    {
        return leadStatus;
    }

    public void setLeadStatus(String leadStatus)
    {
        this.leadStatus = leadStatus;
    }

    public Date getApplyTime()
    {
        return applyTime;
    }

    public void setApplyTime(Date applyTime)
    {
        this.applyTime = applyTime;
    }

    public Date getPushTime()
    {
        return pushTime;
    }

    public void setPushTime(Date pushTime)
    {
        this.pushTime = pushTime;
    }

    public Date getEnrollTime()
    {
        return enrollTime;
    }

    public void setEnrollTime(Date enrollTime)
    {
        this.enrollTime = enrollTime;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("leadId", getLeadId())
            .append("studentId", getStudentId())
            .append("studentName", getStudentName())
            .append("referrerId", getReferrerId())
            .append("referrerName", getReferrerName())
            .append("schoolId", getSchoolId())
            .append("schoolName", getSchoolName())
            .append("leadStatus", getLeadStatus())
            .append("applyTime", getApplyTime())
            .append("pushTime", getPushTime())
            .append("enrollTime", getEnrollTime())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
