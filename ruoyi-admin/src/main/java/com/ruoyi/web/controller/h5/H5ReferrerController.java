package com.ruoyi.web.controller.h5;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
        if (bo == null || StringUtils.isBlank(bo.getPhone()) || StringUtils.isBlank(bo.getPromoCode()))
        {
            throw new ServiceException("Referrer login information is required");
        }
        AdmReferrer referrer = admReferrerService.selectAdmReferrerByPhone(bo.getPhone());
        assertEnabledReferrer(referrer);
        if (!StringUtils.equals(referrer.getPromoCode(), bo.getPromoCode()))
        {
            throw new ServiceException("Referrer is unavailable");
        }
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

        AdmStudent query = new AdmStudent();
        query.setReferrerId(referrer.getReferrerId());
        Map<Long, AdmLead> latestLeadMap = buildLatestLeadMap(referrer.getReferrerId());
        Map<Long, AdmSchool> schoolMap = buildSchoolMap(latestLeadMap);
        List<H5StudentVo> studentVos = admStudentService.selectAdmStudentList(query).stream()
                .map(student -> toStudentVo(student, latestLeadMap.get(student.getStudentId()), schoolMap))
                .collect(Collectors.toList());
        return success(studentVos);
    }

    private H5ReferrerStatsVo buildStats(AdmReferrer referrer)
    {
        Long referrerId = referrer.getReferrerId();
        List<AdmStudent> students = selectStudents(referrerId);
        List<AdmLead> leads = selectLeads(referrerId);
        List<AdmCommission> commissions = selectCommissions(referrerId);

        H5ReferrerStatsVo vo = new H5ReferrerStatsVo();
        vo.setReferrerId(referrer.getReferrerId());
        vo.setReferrerName(referrer.getReferrerName());
        vo.setPromoCode(referrer.getPromoCode());
        vo.setStudentCount((long) students.size());
        vo.setApplyCount(leads.stream().filter(lead -> !INVALID_STATUS.equals(lead.getLeadStatus())).count());
        vo.setEnrollCount(leads.stream().filter(lead -> "3".equals(lead.getLeadStatus()) || "4".equals(lead.getLeadStatus())).count());
        vo.setPendingCommission(sumCommission(commissions, "0"));
        vo.setSettledCommission(sumCommission(commissions, "1"));
        vo.setEstimatedCommission(commissions.stream()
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

    private List<AdmLead> selectLeads(Long referrerId)
    {
        AdmLead query = new AdmLead();
        query.setReferrerId(referrerId);
        return admLeadService.selectAdmLeadList(query);
    }

    private List<AdmCommission> selectCommissions(Long referrerId)
    {
        AdmCommission query = new AdmCommission();
        query.setReferrerId(referrerId);
        return admCommissionService.selectAdmCommissionList(query);
    }

    private BigDecimal sumCommission(List<AdmCommission> commissions, String status)
    {
        return commissions.stream()
                .filter(commission -> status.equals(commission.getCommissionStatus()))
                .map(this::commissionAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal commissionAmount(AdmCommission commission)
    {
        return commission.getCommissionAmount() == null ? BigDecimal.ZERO : commission.getCommissionAmount();
    }

    private Map<Long, AdmLead> buildLatestLeadMap(Long referrerId)
    {
        Map<Long, AdmLead> latestLeadMap = new HashMap<>();
        for (AdmLead lead : selectLeads(referrerId))
        {
            if (lead.getStudentId() != null && !latestLeadMap.containsKey(lead.getStudentId()))
            {
                latestLeadMap.put(lead.getStudentId(), lead);
            }
        }
        return latestLeadMap;
    }

    private Map<Long, AdmSchool> buildSchoolMap(Map<Long, AdmLead> latestLeadMap)
    {
        Set<Long> schoolIds = latestLeadMap.values().stream()
                .map(AdmLead::getSchoolId)
                .filter(id -> id != null)
                .collect(Collectors.toCollection(HashSet::new));
        Map<Long, AdmSchool> schoolMap = new HashMap<>();
        if (schoolIds.isEmpty())
        {
            return schoolMap;
        }
        for (AdmSchool school : admSchoolService.selectAdmSchoolList(new AdmSchool()))
        {
            if (schoolIds.contains(school.getSchoolId()))
            {
                schoolMap.put(school.getSchoolId(), school);
            }
        }
        return schoolMap;
    }

    private H5StudentVo toStudentVo(AdmStudent student, AdmLead lead, Map<Long, AdmSchool> schoolMap)
    {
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
            AdmSchool school = schoolMap.get(lead.getSchoolId());
            if (school != null)
            {
                vo.setSchoolName(school.getSchoolName());
            }
        }
        return vo;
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
}
