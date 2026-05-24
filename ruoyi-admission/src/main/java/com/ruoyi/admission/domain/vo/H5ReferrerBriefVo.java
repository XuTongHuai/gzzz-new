package com.ruoyi.admission.domain.vo;

/**
 * H5 referrer brief view object.
 */
public class H5ReferrerBriefVo
{
    private Long referrerId;

    private String referrerName;

    private String promoCode;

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
}
