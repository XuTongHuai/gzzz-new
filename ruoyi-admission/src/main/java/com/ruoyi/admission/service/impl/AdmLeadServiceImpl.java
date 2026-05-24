package com.ruoyi.admission.service.impl;

import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.admission.domain.AdmLead;
import com.ruoyi.admission.domain.AdmSchool;
import com.ruoyi.admission.domain.AdmStudent;
import com.ruoyi.admission.domain.bo.ApplySchoolBo;
import com.ruoyi.admission.mapper.AdmLeadMapper;
import com.ruoyi.admission.mapper.AdmSchoolMapper;
import com.ruoyi.admission.mapper.AdmStudentMapper;
import com.ruoyi.admission.service.IAdmCommissionService;
import com.ruoyi.admission.service.IAdmLeadService;
import com.ruoyi.common.exception.ServiceException;

/**
 * Admission lead Service implementation
 */
@Service
public class AdmLeadServiceImpl implements IAdmLeadService
{
    @Autowired
    private AdmLeadMapper admLeadMapper;

    @Autowired
    private AdmStudentMapper admStudentMapper;

    @Autowired
    private AdmSchoolMapper admSchoolMapper;

    @Autowired
    private IAdmCommissionService admCommissionService;

    @Override
    public AdmLead selectAdmLeadByLeadId(Long leadId)
    {
        return admLeadMapper.selectAdmLeadByLeadId(leadId);
    }

    @Override
    public List<AdmLead> selectAdmLeadList(AdmLead admLead)
    {
        return admLeadMapper.selectAdmLeadList(admLead);
    }

    @Override
    public AdmLead selectValidLeadByStudentId(Long studentId)
    {
        return admLeadMapper.selectValidAdmLeadByStudentId(studentId);
    }

    @Override
    public int insertAdmLead(AdmLead admLead)
    {
        return admLeadMapper.insertAdmLead(admLead);
    }

    @Override
    public int updateAdmLead(AdmLead admLead)
    {
        return admLeadMapper.updateAdmLead(admLead);
    }

    @Override
    public int deleteAdmLeadByLeadId(Long leadId)
    {
        return admLeadMapper.deleteAdmLeadByLeadId(leadId);
    }

    @Override
    public int deleteAdmLeadByLeadIds(Long[] leadIds)
    {
        return admLeadMapper.deleteAdmLeadByLeadIds(leadIds);
    }

    @Override
    @Transactional
    public AdmLead applySchool(ApplySchoolBo bo)
    {
        AdmStudent student = admStudentMapper.selectAdmStudentByStudentId(bo.getStudentId());
        if (student == null)
        {
            throw new ServiceException("学生不存在");
        }
        AdmSchool school = admSchoolMapper.selectAdmSchoolBySchoolId(bo.getSchoolId());
        if (school == null || !"0".equals(school.getStatus()))
        {
            throw new ServiceException("学校不存在或已停用");
        }
        AdmLead existing = admLeadMapper.selectValidAdmLeadByStudentId(bo.getStudentId());
        if (existing != null)
        {
            throw new ServiceException("学生已有有效报名线索");
        }

        Date now = new Date();
        AdmLead lead = new AdmLead();
        lead.setStudentId(student.getStudentId());
        lead.setReferrerId(student.getReferrerId());
        lead.setSchoolId(school.getSchoolId());
        lead.setLeadStatus("1");
        lead.setApplyTime(now);
        lead.setRemark(bo.getRemark());
        admLeadMapper.insertAdmLead(lead);

        AdmStudent updateStudent = new AdmStudent();
        updateStudent.setStudentId(student.getStudentId());
        updateStudent.setStudentStatus("1");
        admStudentMapper.updateAdmStudent(updateStudent);
        return lead;
    }

    @Override
    @Transactional
    public AdmLead applySchoolByStudentId(Long studentId, Long schoolId, String remark)
    {
        ApplySchoolBo bo = new ApplySchoolBo();
        bo.setStudentId(studentId);
        bo.setSchoolId(schoolId);
        bo.setRemark(remark);
        return applySchool(bo);
    }

    @Override
    @Transactional
    public int markPushed(Long leadId, String username)
    {
        AdmLead lead = requireLead(leadId);
        if (!"1".equals(lead.getLeadStatus()))
        {
            throw new ServiceException("只有已报名线索可以标记为已推送");
        }
        AdmLead updateLead = new AdmLead();
        updateLead.setLeadId(leadId);
        updateLead.setLeadStatus("2");
        updateLead.setPushTime(new Date());
        updateLead.setUpdateBy(username);
        return admLeadMapper.updateAdmLead(updateLead);
    }

    @Override
    @Transactional
    public int markEnrolled(Long leadId, String username)
    {
        AdmLead lead = requireLead(leadId);
        if (!"1".equals(lead.getLeadStatus()) && !"2".equals(lead.getLeadStatus()))
        {
            throw new ServiceException("只有已报名或已推送线索可以标记为已入学");
        }

        AdmLead updateLead = new AdmLead();
        updateLead.setLeadId(leadId);
        updateLead.setLeadStatus("3");
        updateLead.setEnrollTime(new Date());
        updateLead.setUpdateBy(username);
        int rows = admLeadMapper.updateAdmLead(updateLead);

        AdmStudent updateStudent = new AdmStudent();
        updateStudent.setStudentId(lead.getStudentId());
        updateStudent.setStudentStatus("2");
        updateStudent.setUpdateBy(username);
        admStudentMapper.updateAdmStudent(updateStudent);
        admCommissionService.generateForLead(lead, username);
        return rows;
    }

    @Override
    @Transactional
    public int markInvalid(Long leadId, String username)
    {
        AdmLead lead = requireLead(leadId);
        if ("4".equals(lead.getLeadStatus()))
        {
            throw new ServiceException("已结算线索不能标记为无效");
        }
        if ("3".equals(lead.getLeadStatus()))
        {
            throw new ServiceException("已入学线索不能作废");
        }
        if (!"1".equals(lead.getLeadStatus()) && !"2".equals(lead.getLeadStatus()))
        {
            throw new ServiceException("只有已报名或已推送线索可以标记为无效");
        }

        AdmLead updateLead = new AdmLead();
        updateLead.setLeadId(leadId);
        updateLead.setLeadStatus("9");
        updateLead.setUpdateBy(username);
        int rows = admLeadMapper.updateAdmLead(updateLead);

        AdmLead otherValidLead = admLeadMapper.selectValidAdmLeadByStudentId(lead.getStudentId());
        if (otherValidLead == null)
        {
            AdmStudent updateStudent = new AdmStudent();
            updateStudent.setStudentId(lead.getStudentId());
            updateStudent.setStudentStatus("9");
            updateStudent.setUpdateBy(username);
            admStudentMapper.updateAdmStudent(updateStudent);
        }
        return rows;
    }

    private AdmLead requireLead(Long leadId)
    {
        AdmLead lead = admLeadMapper.selectAdmLeadByLeadId(leadId);
        if (lead == null)
        {
            throw new ServiceException("报名线索不存在");
        }
        return lead;
    }
}
