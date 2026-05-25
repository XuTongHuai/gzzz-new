package com.ruoyi.admission.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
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
    private static final String PROMO_CODE_PREFIX = "GZ";

    private static final long MAX_PROMO_CODE_SEQUENCE = 999999L;

    private static final int PROMO_CODE_GENERATE_RETRY_TIMES = 5;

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
        if (!checkPhoneUnique(admReferrer))
        {
            throw new ServiceException("手机号已存在");
        }

        for (int i = 0; i < PROMO_CODE_GENERATE_RETRY_TIMES; i++)
        {
            admReferrer.setPromoCode(generatePromoCode());
            try
            {
                return admReferrerMapper.insertAdmReferrer(admReferrer);
            }
            catch (DuplicateKeyException e)
            {
                if (i == PROMO_CODE_GENERATE_RETRY_TIMES - 1)
                {
                    throw new ServiceException("推广码生成冲突，请重试");
                }
            }
        }
        throw new ServiceException("推广码生成失败，请重试");
    }

    @Override
    public int updateAdmReferrer(AdmReferrer admReferrer)
    {
        if (!checkPhoneUnique(admReferrer))
        {
            throw new ServiceException("手机号已存在");
        }
        admReferrer.setPromoCode(null);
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
        Long maxSequence = admReferrerMapper.selectMaxPromoCodeSequence();
        long nextSequence = maxSequence == null ? 1L : maxSequence + 1L;
        for (int i = 0; i < PROMO_CODE_GENERATE_RETRY_TIMES; i++, nextSequence++)
        {
            if (nextSequence > MAX_PROMO_CODE_SEQUENCE)
            {
                break;
            }
            String promoCode = formatPromoCode(nextSequence);
            if (StringUtils.isNull(admReferrerMapper.checkPromoCodeUnique(promoCode)))
            {
                return promoCode;
            }
        }
        throw new ServiceException("推广码生成失败，请重试");
    }

    private String formatPromoCode(long sequence)
    {
        return PROMO_CODE_PREFIX + String.format("%06d", sequence);
    }
}
