package com.ruoyi.admission.domain.vo;

import java.math.BigDecimal;

/**
 * Public H5 referrer statistics view object.
 */
public class H5ReferrerStatsVo
{
    private Long referrerId;

    private String referrerName;

    private String promoCode;

    private Long studentCount;

    private Long applyCount;

    private Long enrollCount;

    private BigDecimal estimatedCommission;

    private BigDecimal pendingCommission;

    private BigDecimal settledCommission;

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

    public String getPromoCode()
    {
        return promoCode;
    }

    public void setPromoCode(String promoCode)
    {
        this.promoCode = promoCode;
    }

    public Long getStudentCount()
    {
        return studentCount;
    }

    public void setStudentCount(Long studentCount)
    {
        this.studentCount = studentCount;
    }

    public Long getApplyCount()
    {
        return applyCount;
    }

    public void setApplyCount(Long applyCount)
    {
        this.applyCount = applyCount;
    }

    public Long getEnrollCount()
    {
        return enrollCount;
    }

    public void setEnrollCount(Long enrollCount)
    {
        this.enrollCount = enrollCount;
    }

    public BigDecimal getEstimatedCommission()
    {
        return estimatedCommission;
    }

    public void setEstimatedCommission(BigDecimal estimatedCommission)
    {
        this.estimatedCommission = estimatedCommission;
    }

    public BigDecimal getPendingCommission()
    {
        return pendingCommission;
    }

    public void setPendingCommission(BigDecimal pendingCommission)
    {
        this.pendingCommission = pendingCommission;
    }

    public BigDecimal getSettledCommission()
    {
        return settledCommission;
    }

    public void setSettledCommission(BigDecimal settledCommission)
    {
        this.settledCommission = settledCommission;
    }
}
