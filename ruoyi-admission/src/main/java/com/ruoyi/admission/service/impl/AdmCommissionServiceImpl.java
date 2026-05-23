package com.ruoyi.admission.service.impl;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.admission.domain.AdmCommission;
import com.ruoyi.admission.domain.AdmLead;
import com.ruoyi.admission.domain.AdmSchool;
import com.ruoyi.admission.mapper.AdmCommissionMapper;
import com.ruoyi.admission.mapper.AdmLeadMapper;
import com.ruoyi.admission.mapper.AdmSchoolMapper;
import com.ruoyi.admission.service.IAdmCommissionService;
import com.ruoyi.common.exception.ServiceException;

/**
 * Admission commission Service implementation
 */
@Service
public class AdmCommissionServiceImpl implements IAdmCommissionService
{
    @Autowired
    private AdmCommissionMapper admCommissionMapper;

    @Autowired
    private AdmLeadMapper admLeadMapper;

    @Autowired
    private AdmSchoolMapper admSchoolMapper;

    @Override
    public AdmCommission selectAdmCommissionByCommissionId(Long commissionId)
    {
        return admCommissionMapper.selectAdmCommissionByCommissionId(commissionId);
    }

    @Override
    public AdmCommission selectAdmCommissionByLeadId(Long leadId)
    {
        return admCommissionMapper.selectAdmCommissionByLeadId(leadId);
    }

    @Override
    public List<AdmCommission> selectAdmCommissionList(AdmCommission admCommission)
    {
        return admCommissionMapper.selectAdmCommissionList(admCommission);
    }

    @Override
    public int insertAdmCommission(AdmCommission admCommission)
    {
        return admCommissionMapper.insertAdmCommission(admCommission);
    }

    @Override
    public int updateAdmCommission(AdmCommission admCommission)
    {
        return admCommissionMapper.updateAdmCommission(admCommission);
    }

    @Override
    public int deleteAdmCommissionByCommissionId(Long commissionId)
    {
        return admCommissionMapper.deleteAdmCommissionByCommissionId(commissionId);
    }

    @Override
    public int deleteAdmCommissionByCommissionIds(Long[] commissionIds)
    {
        return admCommissionMapper.deleteAdmCommissionByCommissionIds(commissionIds);
    }

    @Override
    public int generateForLead(AdmLead lead, String username)
    {
        AdmCommission existing = admCommissionMapper.selectAdmCommissionByLeadId(lead.getLeadId());
        if (existing != null)
        {
            return 0;
        }
        AdmSchool school = admSchoolMapper.selectAdmSchoolBySchoolId(lead.getSchoolId());
        if (school == null)
        {
            throw new ServiceException("学校不存在");
        }
        AdmCommission commission = new AdmCommission();
        commission.setLeadId(lead.getLeadId());
        commission.setStudentId(lead.getStudentId());
        commission.setReferrerId(lead.getReferrerId());
        commission.setSchoolId(lead.getSchoolId());
        commission.setCommissionAmount(school.getCommissionAmount() == null ? BigDecimal.ZERO : school.getCommissionAmount());
        commission.setCommissionStatus("0");
        commission.setGenerateTime(new Date());
        commission.setCreateBy(username);
        try
        {
            return admCommissionMapper.insertAdmCommission(commission);
        }
        catch (DuplicateKeyException e)
        {
            if (admCommissionMapper.selectAdmCommissionByLeadId(lead.getLeadId()) != null)
            {
                return 0;
            }
            throw e;
        }
    }

    @Override
    @Transactional
    public int settle(Long commissionId, String settleRemark, String username)
    {
        AdmCommission commission = admCommissionMapper.selectAdmCommissionByCommissionId(commissionId);
        if (commission == null)
        {
            throw new ServiceException("佣金记录不存在");
        }
        if (!"0".equals(commission.getCommissionStatus()))
        {
            throw new ServiceException("只有待结算佣金可以结算");
        }
        AdmLead lead = admLeadMapper.selectAdmLeadByLeadId(commission.getLeadId());
        if (lead == null || !"3".equals(lead.getLeadStatus()))
        {
            throw new ServiceException("仅已入学线索可结算");
        }

        AdmCommission updateCommission = new AdmCommission();
        updateCommission.setCommissionId(commissionId);
        updateCommission.setCommissionStatus("1");
        updateCommission.setSettleTime(new Date());
        updateCommission.setSettleRemark(settleRemark);
        updateCommission.setUpdateBy(username);
        int rows = admCommissionMapper.updateAdmCommission(updateCommission);
        admLeadMapper.updateAdmLeadStatus(commission.getLeadId(), "4", username);
        return rows;
    }
}
