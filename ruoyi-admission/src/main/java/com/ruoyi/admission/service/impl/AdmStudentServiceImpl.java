package com.ruoyi.admission.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.admission.domain.AdmReferrer;
import com.ruoyi.admission.domain.AdmStudent;
import com.ruoyi.admission.domain.bo.StudentRegisterBo;
import com.ruoyi.admission.mapper.AdmReferrerMapper;
import com.ruoyi.admission.mapper.AdmStudentMapper;
import com.ruoyi.admission.service.IAdmStudentService;
import com.ruoyi.common.exception.ServiceException;

/**
 * Admission student Service implementation
 */
@Service
public class AdmStudentServiceImpl implements IAdmStudentService
{
    @Autowired
    private AdmStudentMapper admStudentMapper;

    @Autowired
    private AdmReferrerMapper admReferrerMapper;

    @Override
    public AdmStudent selectAdmStudentByStudentId(Long studentId)
    {
        return admStudentMapper.selectAdmStudentByStudentId(studentId);
    }

    @Override
    public AdmStudent selectAdmStudentByPhone(String phone)
    {
        return admStudentMapper.selectAdmStudentByPhone(phone);
    }

    @Override
    public List<AdmStudent> selectAdmStudentList(AdmStudent admStudent)
    {
        return admStudentMapper.selectAdmStudentList(admStudent);
    }

    @Override
    public int insertAdmStudent(AdmStudent admStudent)
    {
        return admStudentMapper.insertAdmStudent(admStudent);
    }

    @Override
    public int updateAdmStudent(AdmStudent admStudent)
    {
        return admStudentMapper.updateAdmStudent(admStudent);
    }

    @Override
    public int deleteAdmStudentByStudentId(Long studentId)
    {
        return admStudentMapper.deleteAdmStudentByStudentId(studentId);
    }

    @Override
    public int deleteAdmStudentByStudentIds(Long[] studentIds)
    {
        return admStudentMapper.deleteAdmStudentByStudentIds(studentIds);
    }

    @Override
    public AdmStudent registerByPromoCode(StudentRegisterBo bo)
    {
        AdmStudent existing = admStudentMapper.selectAdmStudentByPhone(bo.getPhone());
        if (existing != null)
        {
            return existing;
        }
        AdmReferrer referrer = admReferrerMapper.selectAdmReferrerByPromoCode(bo.getPromoCode());
        if (referrer == null || "1".equals(referrer.getStatus()))
        {
            throw new ServiceException("推广链接不可用");
        }

        AdmStudent student = new AdmStudent();
        student.setStudentName(bo.getStudentName());
        student.setPhone(bo.getPhone());
        student.setExamScore(bo.getExamScore());
        student.setDistrict(bo.getDistrict());
        student.setGraduateSchool(bo.getGraduateSchool());
        student.setParentPhone(bo.getParentPhone());
        student.setReferrerId(referrer.getReferrerId());
        student.setStudentStatus("0");
        student.setRegisterSource("h5");
        admStudentMapper.insertAdmStudent(student);
        return student;
    }

    @Override
    public int changeReferrer(Long studentId, Long referrerId, String username)
    {
        AdmStudent student = admStudentMapper.selectAdmStudentByStudentId(studentId);
        if (student == null)
        {
            throw new ServiceException("学生不存在");
        }
        AdmReferrer referrer = admReferrerMapper.selectAdmReferrerByReferrerId(referrerId);
        if (referrer == null || "1".equals(referrer.getStatus()))
        {
            throw new ServiceException("推广链接不可用");
        }
        return admStudentMapper.updateStudentReferrer(studentId, referrerId, username);
    }
}
