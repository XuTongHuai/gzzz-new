package com.ruoyi.admission.service;

import java.util.List;
import com.ruoyi.admission.domain.AdmStudent;
import com.ruoyi.admission.domain.bo.StudentBindReferrerBo;
import com.ruoyi.admission.domain.bo.StudentLoginBo;
import com.ruoyi.admission.domain.bo.StudentProfileBo;
import com.ruoyi.admission.domain.bo.StudentRegisterBo;
import com.ruoyi.admission.domain.bo.StudentResetPasswordBo;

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

    public AdmStudent registerStudent(StudentRegisterBo bo);

    public AdmStudent loginStudent(StudentLoginBo bo);

    public AdmStudent updateStudentProfile(Long studentId, StudentProfileBo bo);

    public AdmStudent bindReferrer(Long studentId, StudentBindReferrerBo bo);

    public int resetStudentPassword(StudentResetPasswordBo bo);

    public int resetStudentPasswordByAdmin(Long studentId, String password, String username);

    public int changeLoginStatus(Long studentId, String loginStatus, String username);

    public AdmStudent registerByPromoCode(StudentRegisterBo bo);

    public int changeReferrer(Long studentId, Long referrerId, String username);
}
