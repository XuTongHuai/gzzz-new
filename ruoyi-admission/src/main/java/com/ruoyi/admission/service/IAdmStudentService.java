package com.ruoyi.admission.service;

import java.util.List;
import com.ruoyi.admission.domain.AdmStudent;
import com.ruoyi.admission.domain.bo.StudentRegisterBo;

/**
 * Admission student Service interface
 */
public interface IAdmStudentService
{
    public AdmStudent selectAdmStudentByStudentId(Long studentId);

    public AdmStudent selectAdmStudentByPhone(String phone);

    public List<AdmStudent> selectAdmStudentList(AdmStudent admStudent);

    public int insertAdmStudent(AdmStudent admStudent);

    public int updateAdmStudent(AdmStudent admStudent);

    public int deleteAdmStudentByStudentId(Long studentId);

    public int deleteAdmStudentByStudentIds(Long[] studentIds);

    public AdmStudent registerByPromoCode(StudentRegisterBo bo);

    public int changeReferrer(Long studentId, Long referrerId, String username);
}
