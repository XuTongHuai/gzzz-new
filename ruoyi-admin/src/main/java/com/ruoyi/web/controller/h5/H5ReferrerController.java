package com.ruoyi.web.controller.h5;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.admission.domain.AdmCommission;
import com.ruoyi.admission.domain.AdmLead;
import com.ruoyi.admission.domain.AdmReferrer;
import com.ruoyi.admission.domain.AdmSchool;
import com.ruoyi.admission.domain.AdmStudent;
import com.ruoyi.admission.domain.bo.ReferrerLoginBo;
import com.ruoyi.admission.domain.vo.H5ReferrerBriefVo;
import com.ruoyi.admission.domain.vo.H5ReferrerStatsVo;
import com.ruoyi.admission.domain.vo.H5StudentVo;
import com.ruoyi.admission.service.IAdmCommissionService;
import com.ruoyi.admission.service.IAdmLeadService;
import com.ruoyi.admission.service.IAdmReferrerService;
import com.ruoyi.admission.service.IAdmSchoolService;
import com.ruoyi.admission.service.IAdmStudentService;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.exception.ServiceException;

/**
 * Public H5 referrer APIs.
 */
@Anonymous
@RestController
@RequestMapping("/h5/referrer")
public class H5ReferrerController extends BaseController
{
    private static final String NORMAL_STATUS = "0";

    private static final String INVALID_STATUS = "9";

    @Autowired
    private IAdmReferrerService admReferrerService;

    @Autowired
    private IAdmStudentService admStudentService;

    @Autowired
    private IAdmLeadService admLeadService;

    @Autowired
    private IAdmSchoolService admSchoolService;

    @Autowired
    private IAdmCommissionService admCommissionService;

    @GetMapping("/promo/{promoCode}")
    public AjaxResult promo(@PathVariable String promoCode)
    {
        AdmReferrer referrer = admReferrerService.selectAdmReferrerByPromoCode(promoCode);
        if (referrer == null || "1".equals(referrer.getStatus()))
        {
            throw new ServiceException("推广链接不可用");
        }
        H5ReferrerBriefVo vo = new H5ReferrerBriefVo();
        vo.setReferrerId(referrer.getReferrerId());
        vo.setReferrerName(referrer.getReferrerName());
        vo.setPromoCode(referrer.getPromoCode());
        return success(vo);
    }

    @PostMapping("/login")
    public AjaxResult login(@RequestBody ReferrerLoginBo bo)
    {
        if (bo == null || StringUtils.isBlank(bo.getAccount()) || StringUtils.isBlank(bo.getPassword()))
        {
            throw new ServiceException("账号和密码不能为空");
        }
        AdmReferrer referrer = admReferrerService.loginReferrer(bo.getAccount(), bo.getPassword());
        return success(buildStats(referrer));
    }

    @GetMapping("/{referrerId}/stats")
    public AjaxResult stats(@PathVariable Long referrerId, @RequestParam String promoCode)
    {
        AdmReferrer referrer = requireReferrer(referrerId, promoCode);
        return success(buildStats(referrer));
    }

    @GetMapping("/{referrerId}/students")
    public AjaxResult students(@PathVariable Long referrerId, @RequestParam String promoCode)
    {
        AdmReferrer referrer = requireReferrer(referrerId, promoCode);

        List<H5StudentVo> studentVos = buildStudentRecords(referrer.getReferrerId()).stream()
                .map(this::toStudentVo)
                .collect(Collectors.toList());
        return success(studentVos);
    }

    private H5ReferrerStatsVo buildStats(AdmReferrer referrer)
    {
        List<ReferrerStudentRecord> records = buildStudentRecords(referrer.getReferrerId());

        H5ReferrerStatsVo vo = new H5ReferrerStatsVo();
        vo.setReferrerId(referrer.getReferrerId());
        vo.setReferrerName(referrer.getReferrerName());
        vo.setPromoCode(referrer.getPromoCode());
        vo.setStudentCount((long) records.size());
        vo.setApplyCount(records.stream().filter(record -> hasValidLead(record.lead)).count());
        vo.setEnrollCount(records.stream().filter(record -> isEnrolledLead(record.lead)).count());
        vo.setPendingCommission(sumCommission(records, "0"));
        vo.setSettledCommission(sumCommission(records, "1"));
        vo.setEstimatedCommission(records.stream()
                .map(record -> record.commission)
                .filter(commission -> commission != null)
                .filter(commission -> !INVALID_STATUS.equals(commission.getCommissionStatus()))
                .map(this::commissionAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        return vo;
    }

    private List<AdmStudent> selectStudents(Long referrerId)
    {
        AdmStudent query = new AdmStudent();
        query.setReferrerId(referrerId);
        return admStudentService.selectAdmStudentList(query);
    }

    private BigDecimal sumCommission(List<ReferrerStudentRecord> records, String status)
    {
        return records.stream()
                .map(record -> record.commission)
                .filter(commission -> commission != null)
                .filter(commission -> status.equals(commission.getCommissionStatus()))
                .map(this::commissionAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal commissionAmount(AdmCommission commission)
    {
        return commission.getCommissionAmount() == null ? BigDecimal.ZERO : commission.getCommissionAmount();
    }

    private List<ReferrerStudentRecord> buildStudentRecords(Long referrerId)
    {
        return selectStudents(referrerId).stream()
                .map(this::buildStudentRecord)
                .collect(Collectors.toList());
    }

    private ReferrerStudentRecord buildStudentRecord(AdmStudent student)
    {
        AdmLead lead = admLeadService.selectValidLeadByStudentId(student.getStudentId());
        AdmSchool school = null;
        AdmCommission commission = null;
        if (lead != null)
        {
            if (lead.getSchoolId() != null)
            {
                school = admSchoolService.selectAdmSchoolBySchoolId(lead.getSchoolId());
            }
            if (lead.getLeadId() != null)
            {
                commission = admCommissionService.selectAdmCommissionByLeadId(lead.getLeadId());
            }
        }
        return new ReferrerStudentRecord(student, lead, school, commission);
    }

    private H5StudentVo toStudentVo(ReferrerStudentRecord record)
    {
        AdmStudent student = record.student;
        AdmLead lead = record.lead;
        H5StudentVo vo = new H5StudentVo();
        vo.setStudentId(student.getStudentId());
        vo.setStudentName(student.getStudentName());
        vo.setPhoneMasked(maskPhone(student.getPhone()));
        vo.setExamScore(student.getExamScore());
        vo.setDistrict(student.getDistrict());
        vo.setGraduateSchool(student.getGraduateSchool());
        vo.setStudentStatus(student.getStudentStatus());
        if (lead != null)
        {
            vo.setLeadStatus(lead.getLeadStatus());
            vo.setApplyTime(lead.getApplyTime());
            vo.setEnrollTime(lead.getEnrollTime());
            if (StringUtils.isNotBlank(lead.getSchoolName()))
            {
                vo.setSchoolName(lead.getSchoolName());
            }
            else if (record.school != null)
            {
                vo.setSchoolName(record.school.getSchoolName());
            }
            if (record.commission != null)
            {
                vo.setCommissionAmount(record.commission.getCommissionAmount());
                vo.setCommissionStatus(record.commission.getCommissionStatus());
            }
        }
        return vo;
    }

    private boolean hasValidLead(AdmLead lead)
    {
        return lead != null && !INVALID_STATUS.equals(lead.getLeadStatus());
    }

    private boolean isEnrolledLead(AdmLead lead)
    {
        return lead != null && ("3".equals(lead.getLeadStatus()) || "4".equals(lead.getLeadStatus()));
    }

    private String maskPhone(String phone)
    {
        if (StringUtils.length(phone) < 7)
        {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }

    private AdmReferrer requireReferrer(Long referrerId, String promoCode)
    {
        AdmReferrer referrer = admReferrerService.selectAdmReferrerByReferrerId(referrerId);
        assertEnabledReferrer(referrer);
        if (!StringUtils.equals(referrer.getPromoCode(), promoCode))
        {
            throw new ServiceException("Referrer is unavailable");
        }
        return referrer;
    }

    private void assertEnabledReferrer(AdmReferrer referrer)
    {
        if (referrer == null || !NORMAL_STATUS.equals(referrer.getStatus()))
        {
            throw new ServiceException("Referrer is unavailable");
        }
    }

    private static class ReferrerStudentRecord
    {
        private final AdmStudent student;

        private final AdmLead lead;

        private final AdmSchool school;

        private final AdmCommission commission;

        private ReferrerStudentRecord(AdmStudent student, AdmLead lead, AdmSchool school, AdmCommission commission)
        {
            this.student = student;
            this.lead = lead;
            this.school = school;
            this.commission = commission;
        }
    }
}
