package com.ruoyi.admission.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.admission.domain.AdmCommission;

/**
 * Admission commission Mapper interface
 */
public interface AdmCommissionMapper
{
    public AdmCommission selectAdmCommissionByCommissionId(Long commissionId);

    public AdmCommission selectAdmCommissionByLeadId(Long leadId);

    public List<AdmCommission> selectAdmCommissionList(AdmCommission admCommission);

    public int insertAdmCommission(AdmCommission admCommission);

    public int updateAdmCommission(AdmCommission admCommission);

    public int updatePendingCommissionReferrerByStudentId(@Param("studentId") Long studentId, @Param("referrerId") Long referrerId, @Param("updateBy") String updateBy);

    public int deleteAdmCommissionByCommissionId(Long commissionId);

    public int deleteAdmCommissionByCommissionIds(Long[] commissionIds);
}
