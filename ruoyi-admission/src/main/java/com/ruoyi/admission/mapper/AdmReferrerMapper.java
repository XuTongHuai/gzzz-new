package com.ruoyi.admission.mapper;

import java.util.List;
import com.ruoyi.admission.domain.AdmReferrer;

/**
 * Admission referrer Mapper interface
 */
public interface AdmReferrerMapper
{
    public AdmReferrer selectAdmReferrerByReferrerId(Long referrerId);

    public AdmReferrer selectAdmReferrerByPhone(String phone);

    public AdmReferrer selectAdmReferrerByPromoCode(String promoCode);

    public List<AdmReferrer> selectAdmReferrerList(AdmReferrer admReferrer);

    public int insertAdmReferrer(AdmReferrer admReferrer);

    public int updateAdmReferrer(AdmReferrer admReferrer);

    public int deleteAdmReferrerByReferrerId(Long referrerId);

    public int deleteAdmReferrerByReferrerIds(Long[] referrerIds);

    public AdmReferrer checkPhoneUnique(String phone);

    public AdmReferrer checkPromoCodeUnique(String promoCode);

    public Long selectMaxPromoCodeSequence();
}
