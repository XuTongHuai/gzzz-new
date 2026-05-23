package com.ruoyi.admission.domain.vo;

import java.math.BigDecimal;

/**
 * Public H5 school view object.
 */
public class H5SchoolVo
{
    private Long schoolId;

    private String schoolName;

    private String district;

    private String coverImage;

    private Integer scoreMin;

    private String hotMajors;

    private String lodging;

    private BigDecimal tuitionMin;

    private BigDecimal tuitionMax;

    private BigDecimal commissionAmount;

    private String intro;

    private Integer matchScore;

    private String matchText;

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

    public String getDistrict()
    {
        return district;
    }

    public void setDistrict(String district)
    {
        this.district = district;
    }

    public String getCoverImage()
    {
        return coverImage;
    }

    public void setCoverImage(String coverImage)
    {
        this.coverImage = coverImage;
    }

    public Integer getScoreMin()
    {
        return scoreMin;
    }

    public void setScoreMin(Integer scoreMin)
    {
        this.scoreMin = scoreMin;
    }

    public String getHotMajors()
    {
        return hotMajors;
    }

    public void setHotMajors(String hotMajors)
    {
        this.hotMajors = hotMajors;
    }

    public String getLodging()
    {
        return lodging;
    }

    public void setLodging(String lodging)
    {
        this.lodging = lodging;
    }

    public BigDecimal getTuitionMin()
    {
        return tuitionMin;
    }

    public void setTuitionMin(BigDecimal tuitionMin)
    {
        this.tuitionMin = tuitionMin;
    }

    public BigDecimal getTuitionMax()
    {
        return tuitionMax;
    }

    public void setTuitionMax(BigDecimal tuitionMax)
    {
        this.tuitionMax = tuitionMax;
    }

    public BigDecimal getCommissionAmount()
    {
        return commissionAmount;
    }

    public void setCommissionAmount(BigDecimal commissionAmount)
    {
        this.commissionAmount = commissionAmount;
    }

    public String getIntro()
    {
        return intro;
    }

    public void setIntro(String intro)
    {
        this.intro = intro;
    }

    public Integer getMatchScore()
    {
        return matchScore;
    }

    public void setMatchScore(Integer matchScore)
    {
        this.matchScore = matchScore;
    }

    public String getMatchText()
    {
        return matchText;
    }

    public void setMatchText(String matchText)
    {
        this.matchText = matchText;
    }
}
