package com.ruoyi.admission.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.admission.domain.AdmStudent;

/**
 * Admission student Mapper interface
 */
public interface AdmStudentMapper
{
    public AdmStudent selectAdmStudentByStudentId(Long studentId);

    public AdmStudent selectAdmStudentByPhone(String phone);

    public List<AdmStudent> selectAdmStudentList(AdmStudent admStudent);

    public int insertAdmStudent(AdmStudent admStudent);

    public int updateAdmStudent(AdmStudent admStudent);

    public int updateStudentReferrer(@Param("studentId") Long studentId, @Param("referrerId") Long referrerId, @Param("updateBy") String updateBy);

    public int bindStudentReferrerIfAbsent(@Param("studentId") Long studentId, @Param("referrerId") Long referrerId, @Param("updateBy") String updateBy);

    public int updateStudentPassword(@Param("studentId") Long studentId, @Param("passwordHash") String passwordHash, @Param("updateBy") String updateBy);

    public int updateStudentLoginInfo(@Param("studentId") Long studentId);

    public int updateStudentLoginStatus(@Param("studentId") Long studentId, @Param("loginStatus") String loginStatus, @Param("updateBy") String updateBy);

    public int deleteAdmStudentByStudentId(Long studentId);

    public int deleteAdmStudentByStudentIds(Long[] studentIds);
}
