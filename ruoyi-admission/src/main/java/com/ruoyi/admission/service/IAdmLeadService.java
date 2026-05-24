package com.ruoyi.admission.service;

import java.util.List;
import com.ruoyi.admission.domain.AdmLead;
import com.ruoyi.admission.domain.bo.ApplySchoolBo;

/**
 * Admission lead Service interface
 */
public interface IAdmLeadService
{
    public AdmLead selectAdmLeadByLeadId(Long leadId);

    public List<AdmLead> selectAdmLeadList(AdmLead admLead);

    public AdmLead selectValidLeadByStudentId(Long studentId);

    public int insertAdmLead(AdmLead admLead);

    public int updateAdmLead(AdmLead admLead);

    public int deleteAdmLeadByLeadId(Long leadId);

    public int deleteAdmLeadByLeadIds(Long[] leadIds);

    public AdmLead applySchool(ApplySchoolBo bo);

    public AdmLead applySchoolByStudentId(Long studentId, Long schoolId, String remark);

    public int markPushed(Long leadId, String username);

    public int markEnrolled(Long leadId, String username);

    public int markInvalid(Long leadId, String username);
}
