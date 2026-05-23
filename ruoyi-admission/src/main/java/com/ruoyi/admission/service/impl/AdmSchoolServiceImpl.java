package com.ruoyi.admission.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.admission.domain.AdmSchool;
import com.ruoyi.admission.mapper.AdmSchoolMapper;
import com.ruoyi.admission.service.IAdmSchoolService;

/**
 * 招生学校Service业务层处理
 */
@Service
public class AdmSchoolServiceImpl implements IAdmSchoolService
{
    @Autowired
    private AdmSchoolMapper admSchoolMapper;

    @Override
    public AdmSchool selectAdmSchoolBySchoolId(Long schoolId)
    {
        return admSchoolMapper.selectAdmSchoolBySchoolId(schoolId);
    }

    @Override
    public List<AdmSchool> selectAdmSchoolList(AdmSchool admSchool)
    {
        return admSchoolMapper.selectAdmSchoolList(admSchool);
    }

    @Override
    public int insertAdmSchool(AdmSchool admSchool)
    {
        return admSchoolMapper.insertAdmSchool(admSchool);
    }

    @Override
    public int updateAdmSchool(AdmSchool admSchool)
    {
        return admSchoolMapper.updateAdmSchool(admSchool);
    }

    @Override
    public int deleteAdmSchoolBySchoolId(Long schoolId)
    {
        return admSchoolMapper.deleteAdmSchoolBySchoolId(schoolId);
    }

    @Override
    public int deleteAdmSchoolBySchoolIds(Long[] schoolIds)
    {
        return admSchoolMapper.deleteAdmSchoolBySchoolIds(schoolIds);
    }
}
