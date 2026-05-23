package com.ruoyi.admission.service.impl;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.admission.domain.AdmReferrer;
import com.ruoyi.admission.mapper.AdmReferrerMapper;
import com.ruoyi.admission.service.IAdmReferrerService;
import com.ruoyi.common.constant.UserConstants;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;

/**
 * Admission referrer Service implementation
 */
@Service
public class AdmReferrerServiceImpl implements IAdmReferrerService
{
    private static final String PROMO_CODE_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    @Autowired
    private AdmReferrerMapper admReferrerMapper;

    @Override
    public AdmReferrer selectAdmReferrerByReferrerId(Long referrerId)
    {
        return admReferrerMapper.selectAdmReferrerByReferrerId(referrerId);
    }

    @Override
    public AdmReferrer selectAdmReferrerByPhone(String phone)
    {
        return admReferrerMapper.selectAdmReferrerByPhone(phone);
    }

    @Override
    public AdmReferrer selectAdmReferrerByPromoCode(String promoCode)
    {
        return admReferrerMapper.selectAdmReferrerByPromoCode(promoCode);
    }

    @Override
    public List<AdmReferrer> selectAdmReferrerList(AdmReferrer admReferrer)
    {
        return admReferrerMapper.selectAdmReferrerList(admReferrer);
    }

    @Override
    public int insertAdmReferrer(AdmReferrer admReferrer)
    {
        if (StringUtils.isEmpty(admReferrer.getPromoCode()))
        {
            admReferrer.setPromoCode(generatePromoCode());
        }
        if (!checkPhoneUnique(admReferrer))
        {
            throw new ServiceException("手机号已存在");
        }
        if (!checkPromoCodeUnique(admReferrer))
        {
            throw new ServiceException("推广码已存在");
        }
        return admReferrerMapper.insertAdmReferrer(admReferrer);
    }

    @Override
    public int updateAdmReferrer(AdmReferrer admReferrer)
    {
        if (!checkPhoneUnique(admReferrer))
        {
            throw new ServiceException("手机号已存在");
        }
        if (!checkPromoCodeUnique(admReferrer))
        {
            throw new ServiceException("推广码已存在");
        }
        return admReferrerMapper.updateAdmReferrer(admReferrer);
    }

    @Override
    public int deleteAdmReferrerByReferrerId(Long referrerId)
    {
        return admReferrerMapper.deleteAdmReferrerByReferrerId(referrerId);
    }

    @Override
    public int deleteAdmReferrerByReferrerIds(Long[] referrerIds)
    {
        return admReferrerMapper.deleteAdmReferrerByReferrerIds(referrerIds);
    }

    @Override
    public boolean checkPhoneUnique(AdmReferrer admReferrer)
    {
        Long referrerId = StringUtils.isNull(admReferrer.getReferrerId()) ? -1L : admReferrer.getReferrerId();
        AdmReferrer info = admReferrerMapper.checkPhoneUnique(admReferrer.getPhone());
        if (StringUtils.isNotNull(info) && info.getReferrerId().longValue() != referrerId.longValue())
        {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    @Override
    public boolean checkPromoCodeUnique(AdmReferrer admReferrer)
    {
        Long referrerId = StringUtils.isNull(admReferrer.getReferrerId()) ? -1L : admReferrer.getReferrerId();
        AdmReferrer info = admReferrerMapper.checkPromoCodeUnique(admReferrer.getPromoCode());
        if (StringUtils.isNotNull(info) && info.getReferrerId().longValue() != referrerId.longValue())
        {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    private String generatePromoCode()
    {
        for (int i = 0; i < 5; i++)
        {
            String promoCode = "R" + Long.toString(System.currentTimeMillis(), 36).toUpperCase() + randomSuffix(6);
            if (StringUtils.isNull(admReferrerMapper.checkPromoCodeUnique(promoCode)))
            {
                return promoCode;
            }
        }
        throw new ServiceException("生成推广码失败，请重试");
    }

    private String randomSuffix(int length)
    {
        StringBuilder suffix = new StringBuilder(length);
        for (int i = 0; i < length; i++)
        {
            suffix.append(PROMO_CODE_CHARS.charAt(ThreadLocalRandom.current().nextInt(PROMO_CODE_CHARS.length())));
        }
        return suffix.toString();
    }
}
