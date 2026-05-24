package com.ruoyi.admission.domain.vo;

import java.util.List;

/**
 * H5 student home view object.
 */
public class H5StudentHomeVo
{
    private H5StudentProfileVo student;

    private H5StudentLeadVo lead;

    private Integer favoriteCount;

    private List<H5SchoolVo> recommendSchools;

    public H5StudentProfileVo getStudent()
    {
        return student;
    }

    public void setStudent(H5StudentProfileVo student)
    {
        this.student = student;
    }

    public H5StudentLeadVo getLead()
    {
        return lead;
    }

    public void setLead(H5StudentLeadVo lead)
    {
        this.lead = lead;
    }

    public Integer getFavoriteCount()
    {
        return favoriteCount;
    }

    public void setFavoriteCount(Integer favoriteCount)
    {
        this.favoriteCount = favoriteCount;
    }

    public List<H5SchoolVo> getRecommendSchools()
    {
        return recommendSchools;
    }

    public void setRecommendSchools(List<H5SchoolVo> recommendSchools)
    {
        this.recommendSchools = recommendSchools;
    }
}
