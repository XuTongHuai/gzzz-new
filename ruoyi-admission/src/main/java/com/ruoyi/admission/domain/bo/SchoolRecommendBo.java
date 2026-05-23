package com.ruoyi.admission.domain.bo;

import java.math.BigDecimal;

/**
 * Public H5 school recommendation request.
 */
public class SchoolRecommendBo
{
    private Long studentId;

    private Integer examScore;

    private String district;

    private String lodgingNeed;

    private BigDecimal tuitionBudget;

    private String majorDirection;

    public Long getStudentId()
    {
        return studentId;
    }

    public void setStudentId(Long studentId)
    {
        this.studentId = studentId;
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
}
