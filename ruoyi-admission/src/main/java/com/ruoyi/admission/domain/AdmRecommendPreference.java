package com.ruoyi.admission.domain;

import java.math.BigDecimal;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 学生推荐偏好对象 adm_recommend_preference
 */
public class AdmRecommendPreference extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 偏好ID */
    private Long preferenceId;

    /** 学生ID */
    @Excel(name = "学生ID")
    private Long studentId;

    /** 住宿需求（1需要 2不需要） */
    @Excel(name = "住宿需求", readConverterExp = "1=需要,2=不需要")
    private String lodgingNeed;

    /** 学费预算 */
    @Excel(name = "学费预算")
    private BigDecimal tuitionBudget;

    /** 意向专业方向 */
    @Excel(name = "意向专业方向")
    private String majorDirection;

    public Long getPreferenceId()
    {
        return preferenceId;
    }

    public void setPreferenceId(Long preferenceId)
    {
        this.preferenceId = preferenceId;
    }

    public Long getStudentId()
    {
        return studentId;
    }

    public void setStudentId(Long studentId)
    {
        this.studentId = studentId;
    }

    public String getLodgingNeed()
    {
        return lodgingNeed;
    }

    public void setLodgingNeed(String lodgingNeed)
    {
        this.lodgingNeed = lodgingNeed;
    }

    public BigDecimal getTuitionBudget()
    {
        return tuitionBudget;
    }

    public void setTuitionBudget(BigDecimal tuitionBudget)
    {
        this.tuitionBudget = tuitionBudget;
    }

    public String getMajorDirection()
    {
        return majorDirection;
    }

    public void setMajorDirection(String majorDirection)
    {
        this.majorDirection = majorDirection;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("preferenceId", getPreferenceId())
            .append("studentId", getStudentId())
            .append("lodgingNeed", getLodgingNeed())
            .append("tuitionBudget", getTuitionBudget())
            .append("majorDirection", getMajorDirection())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
