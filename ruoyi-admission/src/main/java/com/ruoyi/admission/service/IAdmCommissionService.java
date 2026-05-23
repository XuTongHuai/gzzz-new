package com.ruoyi.admission.service;

import java.util.List;
import com.ruoyi.admission.domain.AdmCommission;
import com.ruoyi.admission.domain.AdmLead;

/**
 * Admission commission Service interface
 */
public interface IAdmCommissionService
{
    public AdmCommission selectAdmCommissionByCommissionId(Long commissionId);

    public AdmCommission selectAdmCommissionByLeadId(Long leadId);

    public List<AdmCommission> selectAdmCommissionList(AdmCommission admCommission);

    public int insertAdmCommission(AdmCommission admCommission);

    public int updateAdmCommission(AdmCommission admCommission);

    public int deleteAdmCommissionByCommissionId(Long commissionId);

    public int deleteAdmCommissionByCommissionIds(Long[] commissionIds);

    public int generateForLead(AdmLead lead, String username);

    public int settle(Long commissionId, String settleRemark, String username);
}
