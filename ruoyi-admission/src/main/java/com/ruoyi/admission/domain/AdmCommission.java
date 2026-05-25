package com.ruoyi.admission.domain;

import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 招生佣金记录对象 adm_commission
 */
public class AdmCommission extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 佣金ID */
    private Long commissionId;

    /** 线索ID */
    @Excel(name = "线索ID")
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

    /** 学校ID */
    @Excel(name = "学校ID")
    private Long schoolId;

    /** 学校名称 */
    @Excel(name = "学校名称")
    private String schoolName;

    /** 佣金金额 */
    @Excel(name = "佣金金额")
    private BigDecimal commissionAmount;

    /** 佣金状态（0待结算 1已结算 9无效） */
    @Excel(name = "佣金状态", readConverterExp = "0=待结算,1=已结算,9=无效")
    private String commissionStatus;

    /** 生成时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "生成时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date generateTime;

    /** 结算时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "结算时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date settleTime;

    /** 结算备注 */
    @Excel(name = "结算备注")
    private String settleRemark;

    public Long getCommissionId()
    {
        return commissionId;
    }

    public void setCommissionId(Long commissionId)
    {
        this.commissionId = commissionId;
    }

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

    public BigDecimal getCommissionAmount()
    {
        return commissionAmount;
    }

    public void setCommissionAmount(BigDecimal commissionAmount)
    {
        this.commissionAmount = commissionAmount;
    }

    public String getCommissionStatus()
    {
        return commissionStatus;
    }

    public void setCommissionStatus(String commissionStatus)
    {
        this.commissionStatus = commissionStatus;
    }

    public Date getGenerateTime()
    {
        return generateTime;
    }

    public void setGenerateTime(Date generateTime)
    {
        this.generateTime = generateTime;
    }

    public Date getSettleTime()
    {
        return settleTime;
    }

    public void setSettleTime(Date settleTime)
    {
        this.settleTime = settleTime;
    }

    public String getSettleRemark()
    {
        return settleRemark;
    }

    public void setSettleRemark(String settleRemark)
    {
        this.settleRemark = settleRemark;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("commissionId", getCommissionId())
            .append("leadId", getLeadId())
            .append("studentId", getStudentId())
            .append("studentName", getStudentName())
            .append("referrerId", getReferrerId())
            .append("referrerName", getReferrerName())
            .append("schoolId", getSchoolId())
            .append("schoolName", getSchoolName())
            .append("commissionAmount", getCommissionAmount())
            .append("commissionStatus", getCommissionStatus())
            .append("generateTime", getGenerateTime())
            .append("settleTime", getSettleTime())
            .append("settleRemark", getSettleRemark())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
