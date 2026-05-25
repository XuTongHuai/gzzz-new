package com.ruoyi.admission.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.admission.domain.AdmLead;

/**
 * Admission lead Mapper interface
 */
public interface AdmLeadMapper
{
    public AdmLead selectAdmLeadByLeadId(Long leadId);

    public AdmLead selectValidAdmLeadByStudentId(Long studentId);

    public List<AdmLead> selectAdmLeadList(AdmLead admLead);

    public int insertAdmLead(AdmLead admLead);

    public int updateAdmLead(AdmLead admLead);

    public int updateAdmLeadStatus(@Param("leadId") Long leadId, @Param("leadStatus") String leadStatus, @Param("updateBy") String updateBy);

    public int updateUnsettledLeadReferrerByStudentId(@Param("studentId") Long studentId, @Param("referrerId") Long referrerId, @Param("updateBy") String updateBy);

    public int deleteAdmLeadByLeadId(Long leadId);

    public int deleteAdmLeadByLeadIds(Long[] leadIds);
}
