package com.ruoyi.admission.service;

import java.util.List;
import com.ruoyi.admission.domain.AdmSchool;

/**
 * 招生学校Service接口
 */
public interface IAdmSchoolService
{
    public AdmSchool selectAdmSchoolBySchoolId(Long schoolId);

    public List<AdmSchool> selectAdmSchoolList(AdmSchool admSchool);

    public int insertAdmSchool(AdmSchool admSchool);

    public int updateAdmSchool(AdmSchool admSchool);

    public int deleteAdmSchoolBySchoolId(Long schoolId);

    public int deleteAdmSchoolBySchoolIds(Long[] schoolIds);
}
