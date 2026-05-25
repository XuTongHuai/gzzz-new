package com.ruoyi.admission.service.impl;

import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.ruoyi.admission.domain.AdmReferrer;
import com.ruoyi.admission.domain.AdmStudent;
import com.ruoyi.admission.domain.bo.StudentBindReferrerBo;
import com.ruoyi.admission.domain.bo.StudentLoginBo;
import com.ruoyi.admission.domain.bo.StudentProfileBo;
import com.ruoyi.admission.domain.bo.StudentRegisterBo;
import com.ruoyi.admission.domain.bo.StudentResetPasswordBo;
import com.ruoyi.admission.mapper.AdmCommissionMapper;
import com.ruoyi.admission.mapper.AdmLeadMapper;
import com.ruoyi.admission.mapper.AdmReferrerMapper;
import com.ruoyi.admission.mapper.AdmStudentMapper;
import com.ruoyi.admission.service.IAdmStudentService;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;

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

    @Autowired
    private AdmLeadMapper admLeadMapper;

    @Autowired
    private AdmCommissionMapper admCommissionMapper;

    @Value("${admission.h5.student.dev-reset-code-enabled:false}")
    private boolean devResetCodeEnabled;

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
    public AdmStudent registerStudent(StudentRegisterBo bo)
    {
        validateRegisterBo(bo);
        AdmStudent existing = admStudentMapper.selectAdmStudentByPhone(bo.getPhone());
        if (existing != null)
        {
            throw new ServiceException("手机号已注册，请直接登录");
        }

        AdmStudent student = new AdmStudent();
        student.setStudentName(bo.getStudentName());
        student.setPhone(bo.getPhone());
        student.setExamScore(bo.getExamScore());
        student.setDistrict(bo.getDistrict());
        student.setGraduateSchool(bo.getGraduateSchool());
        student.setParentPhone(bo.getParentPhone());
        student.setPasswordHash(SecurityUtils.encryptPassword(bo.getPassword()));
        student.setStudentStatus("0");
        student.setLoginStatus("0");
        student.setRegisterSource("h5");

        if (StringUtils.isNotBlank(bo.getPromoCode()))
        {
            AdmReferrer referrer = admReferrerMapper.selectAdmReferrerByPromoCode(bo.getPromoCode());
            if (referrer == null || "1".equals(referrer.getStatus()))
            {
                throw new ServiceException("推广链接不可用");
            }
            student.setReferrerId(referrer.getReferrerId());
        }

        admStudentMapper.insertAdmStudent(student);
        return student;
    }

    @Override
    public AdmStudent loginStudent(StudentLoginBo bo)
    {
        if (bo == null || StringUtils.isBlank(bo.getPhone()) || StringUtils.isBlank(bo.getPassword()))
        {
            throw new ServiceException("手机号和密码不能为空");
        }
        AdmStudent student = admStudentMapper.selectAdmStudentByPhone(bo.getPhone());
        if (student == null || StringUtils.isBlank(student.getPasswordHash())
                || !SecurityUtils.matchesPassword(bo.getPassword(), student.getPasswordHash()))
        {
            throw new ServiceException("手机号或密码错误");
        }
        if ("1".equals(student.getLoginStatus()))
        {
            throw new ServiceException("账号已被禁用");
        }
        if ("9".equals(student.getStudentStatus()))
        {
            throw new ServiceException("学生状态无效");
        }
        admStudentMapper.updateStudentLoginInfo(student.getStudentId());
        return student;
    }

    @Override
    public AdmStudent updateStudentProfile(Long studentId, StudentProfileBo bo)
    {
        AdmStudent student = requireStudent(studentId);
        if (bo == null)
        {
            throw new ServiceException("学生信息不能为空");
        }

        AdmStudent update = new AdmStudent();
        update.setStudentId(student.getStudentId());
        update.setStudentName(bo.getStudentName());
        update.setExamScore(bo.getExamScore());
        update.setDistrict(bo.getDistrict());
        update.setGraduateSchool(bo.getGraduateSchool());
        update.setParentPhone(bo.getParentPhone());
        admStudentMapper.updateAdmStudent(update);
        return admStudentMapper.selectAdmStudentByStudentId(studentId);
    }

    @Override
    public AdmStudent bindReferrer(Long studentId, StudentBindReferrerBo bo)
    {
        AdmStudent student = requireStudent(studentId);
        if (student.getReferrerId() != null)
        {
            throw new ServiceException("学生已绑定推荐人");
        }
        if (bo == null || StringUtils.isBlank(bo.getPromoCode()))
        {
            throw new ServiceException("推广码不能为空");
        }
        AdmReferrer referrer = admReferrerMapper.selectAdmReferrerByPromoCode(bo.getPromoCode());
        if (referrer == null || "1".equals(referrer.getStatus()))
        {
            throw new ServiceException("推广链接不可用");
        }
        int rows = admStudentMapper.bindStudentReferrerIfAbsent(studentId, referrer.getReferrerId(), "h5_student");
        if (rows == 0)
        {
            throw new ServiceException("学生已绑定推荐人");
        }
        return admStudentMapper.selectAdmStudentByStudentId(studentId);
    }

    @Override
    public int resetStudentPassword(StudentResetPasswordBo bo)
    {
        if (bo == null || StringUtils.isBlank(bo.getPhone()) || StringUtils.isBlank(bo.getPassword()))
        {
            throw new ServiceException("手机号和新密码不能为空");
        }
        if (!devResetCodeEnabled)
        {
            throw new ServiceException("\u9a8c\u8bc1\u7801\u670d\u52a1\u672a\u542f\u7528");
        }
        if (StringUtils.isBlank(bo.getCode()) || !"123456".equals(bo.getCode()))
        {
            throw new ServiceException("验证码不正确");
        }
        AdmStudent student = admStudentMapper.selectAdmStudentByPhone(bo.getPhone());
        if (student == null)
        {
            throw new ServiceException("学生不存在");
        }
        return admStudentMapper.updateStudentPassword(student.getStudentId(), SecurityUtils.encryptPassword(bo.getPassword()), "h5_student_reset");
    }

    @Override
    public int resetStudentPasswordByAdmin(Long studentId, String password, String username)
    {
        AdmStudent student = requireStudent(studentId);
        if (StringUtils.isBlank(password))
        {
            throw new ServiceException("新密码不能为空");
        }
        return admStudentMapper.updateStudentPassword(student.getStudentId(), SecurityUtils.encryptPassword(password), username);
    }

    @Override
    public int changeLoginStatus(Long studentId, String loginStatus, String username)
    {
        requireStudent(studentId);
        if (!"0".equals(loginStatus) && !"1".equals(loginStatus))
        {
            throw new ServiceException("登录状态不正确");
        }
        return admStudentMapper.updateStudentLoginStatus(studentId, loginStatus, username);
    }

    @Override
    public AdmStudent registerByPromoCode(StudentRegisterBo bo)
    {
        return registerStudent(bo);
    }

    @Override
    public int changeReferrer(Long studentId, Long referrerId, String username)
    {
        AdmStudent student = requireStudent(studentId);
        int rows;
        if (referrerId == null)
        {
            rows = admStudentMapper.updateStudentReferrer(student.getStudentId(), null, username);
            syncUnsettledAdmissionOwner(student.getStudentId(), null, username);
            return rows;
        }
        AdmReferrer referrer = admReferrerMapper.selectAdmReferrerByReferrerId(referrerId);
        if (referrer == null || "1".equals(referrer.getStatus()))
        {
            throw new ServiceException("推广链接不可用");
        }
        rows = admStudentMapper.updateStudentReferrer(student.getStudentId(), referrerId, username);
        syncUnsettledAdmissionOwner(student.getStudentId(), referrerId, username);
        return rows;
    }

    private void syncUnsettledAdmissionOwner(Long studentId, Long referrerId, String username)
    {
        admLeadMapper.updateUnsettledLeadReferrerByStudentId(studentId, referrerId, username);
        admCommissionMapper.updatePendingCommissionReferrerByStudentId(studentId, referrerId, username);
    }

    private void validateRegisterBo(StudentRegisterBo bo)
    {
        if (bo == null)
        {
            throw new ServiceException("注册信息不能为空");
        }
        if (StringUtils.isBlank(bo.getPhone()))
        {
            throw new ServiceException("手机号不能为空");
        }
        if (StringUtils.isBlank(bo.getPassword()))
        {
            throw new ServiceException("密码不能为空");
        }
        if (StringUtils.isBlank(bo.getStudentName()))
        {
            throw new ServiceException("学生姓名不能为空");
        }
        if (bo.getExamScore() == null)
        {
            throw new ServiceException("中考分数不能为空");
        }
        if (StringUtils.isBlank(bo.getDistrict()))
        {
            throw new ServiceException("所在区县不能为空");
        }
    }

    private AdmStudent requireStudent(Long studentId)
    {
        AdmStudent student = admStudentMapper.selectAdmStudentByStudentId(studentId);
        if (student == null)
        {
            throw new ServiceException("学生不存在");
        }
        return student;
    }
}
