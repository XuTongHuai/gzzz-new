package com.ruoyi.admission.service;

import java.util.List;
import com.ruoyi.admission.domain.AdmReferrer;

/**
 * Admission referrer Service interface
 */
public interface IAdmReferrerService
{
    public AdmReferrer selectAdmReferrerByReferrerId(Long referrerId);

    public AdmReferrer selectAdmReferrerByPhone(String phone);

    public AdmReferrer selectAdmReferrerByPromoCode(String promoCode);

    public AdmReferrer loginReferrer(String account, String password);

    public List<AdmReferrer> selectAdmReferrerList(AdmReferrer admReferrer);

    public int insertAdmReferrer(AdmReferrer admReferrer);

    public int updateAdmReferrer(AdmReferrer admReferrer);

    public int resetReferrerPasswordByAdmin(Long referrerId, String password, String username);

    public int deleteAdmReferrerByReferrerId(Long referrerId);

    public int deleteAdmReferrerByReferrerIds(Long[] referrerIds);

    public boolean checkPhoneUnique(AdmReferrer admReferrer);

    public boolean checkPromoCodeUnique(AdmReferrer admReferrer);
}
