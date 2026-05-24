package com.ruoyi.web.controller.h5;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.admission.domain.AdmLead;
import com.ruoyi.admission.domain.AdmReferrer;
import com.ruoyi.admission.domain.AdmSchool;
import com.ruoyi.admission.domain.AdmStudent;
import com.ruoyi.admission.domain.bo.ApplySchoolBo;
import com.ruoyi.admission.domain.bo.StudentBindReferrerBo;
import com.ruoyi.admission.domain.bo.StudentProfileBo;
import com.ruoyi.admission.domain.vo.H5SchoolVo;
import com.ruoyi.admission.domain.vo.H5StudentHomeVo;
import com.ruoyi.admission.domain.vo.H5StudentLeadVo;
import com.ruoyi.admission.domain.vo.H5StudentProfileVo;
import com.ruoyi.admission.service.IAdmLeadService;
import com.ruoyi.admission.service.IAdmReferrerService;
import com.ruoyi.admission.service.IAdmSchoolService;
import com.ruoyi.admission.service.IAdmStudentFavoriteService;
import com.ruoyi.admission.service.IAdmStudentService;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.web.service.H5StudentTokenService;
import jakarta.servlet.http.HttpServletRequest;

@Anonymous
@RestController
@RequestMapping("/h5/student")
public class H5StudentController extends BaseController
{
    private static final String NORMAL_STATUS = "0";

    @Autowired
    private H5StudentTokenService h5StudentTokenService;

    @Autowired
    private IAdmStudentService admStudentService;

    @Autowired
    private IAdmStudentFavoriteService admStudentFavoriteService;

    @Autowired
    private IAdmLeadService admLeadService;

    @Autowired
    private IAdmSchoolService admSchoolService;

    @Autowired
    private IAdmReferrerService admReferrerService;

    @GetMapping("/home")
    public AjaxResult home(HttpServletRequest request)
    {
        Long studentId = h5StudentTokenService.requireStudentId(request);
        H5StudentHomeVo vo = new H5StudentHomeVo();
        vo.setStudent(toProfileVo(requireStudent(studentId)));
        vo.setLead(toLeadVo(admLeadService.selectValidLeadByStudentId(studentId)));
        vo.setFavoriteCount(admStudentFavoriteService.countByStudentId(studentId));
        vo.setRecommendSchools(selectEnabledSchools().stream()
                .sorted(Comparator.comparing(AdmSchool::getCreateTime, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(AdmSchool::getSchoolId, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(3)
                .map(this::toSchoolVo)
                .collect(Collectors.toList()));
        return success(vo);
    }

    @GetMapping("/profile")
    public AjaxResult profile(HttpServletRequest request)
    {
        Long studentId = h5StudentTokenService.requireStudentId(request);
        return success(toProfileVo(requireStudent(studentId)));
    }

    @PutMapping("/profile")
    public AjaxResult updateProfile(HttpServletRequest request, @RequestBody StudentProfileBo bo)
    {
        Long studentId = h5StudentTokenService.requireStudentId(request);
        return success(toProfileVo(admStudentService.updateStudentProfile(studentId, bo)));
    }

    @PostMapping("/referrer/bind")
    public AjaxResult bindReferrer(HttpServletRequest request, @RequestBody StudentBindReferrerBo bo)
    {
        Long studentId = h5StudentTokenService.requireStudentId(request);
        return success(toProfileVo(admStudentService.bindReferrer(studentId, bo)));
    }

    @GetMapping("/favorites")
    public AjaxResult favorites(HttpServletRequest request)
    {
        Long studentId = h5StudentTokenService.requireStudentId(request);
        return success(admStudentFavoriteService.selectFavoriteSchoolsByStudentId(studentId).stream()
                .map(this::toSchoolVo)
                .collect(Collectors.toList()));
    }

    @PostMapping("/favorites/{schoolId}")
    public AjaxResult favorite(HttpServletRequest request, @PathVariable Long schoolId)
    {
        Long studentId = h5StudentTokenService.requireStudentId(request);
        return toAjax(admStudentFavoriteService.favoriteSchool(studentId, schoolId));
    }

    @DeleteMapping("/favorites/{schoolId}")
    public AjaxResult cancelFavorite(HttpServletRequest request, @PathVariable Long schoolId)
    {
        Long studentId = h5StudentTokenService.requireStudentId(request);
        return toAjax(admStudentFavoriteService.cancelFavorite(studentId, schoolId));
    }

    @GetMapping("/lead")
    public AjaxResult lead(HttpServletRequest request)
    {
        Long studentId = h5StudentTokenService.requireStudentId(request);
        return success(toLeadVo(admLeadService.selectValidLeadByStudentId(studentId)));
    }

    @PostMapping("/lead/apply")
    public AjaxResult apply(HttpServletRequest request, @RequestBody ApplySchoolBo bo)
    {
        Long studentId = h5StudentTokenService.requireStudentId(request);
        if (bo == null || bo.getSchoolId() == null)
        {
            throw new ServiceException("报名学校不能为空");
        }
        return success(toLeadVo(admLeadService.applySchoolByStudentId(studentId, bo.getSchoolId(), bo.getRemark())));
    }

    private AdmStudent requireStudent(Long studentId)
    {
        AdmStudent student = admStudentService.selectAdmStudentByStudentId(studentId);
        if (student == null)
        {
            throw new ServiceException("学生不存在");
        }
        return student;
    }

    private List<AdmSchool> selectEnabledSchools()
    {
        AdmSchool query = new AdmSchool();
        query.setStatus(NORMAL_STATUS);
        return admSchoolService.selectAdmSchoolList(query);
    }

    private H5StudentProfileVo toProfileVo(AdmStudent student)
    {
        H5StudentProfileVo vo = new H5StudentProfileVo();
        vo.setStudentId(student.getStudentId());
        vo.setStudentName(student.getStudentName());
        vo.setPhoneMasked(maskPhone(student.getPhone()));
        vo.setExamScore(student.getExamScore());
        vo.setDistrict(student.getDistrict());
        vo.setGraduateSchool(student.getGraduateSchool());
        vo.setParentPhone(student.getParentPhone());
        vo.setReferrerId(student.getReferrerId());
        vo.setReferrerName(selectReferrerName(student.getReferrerId()));
        vo.setStudentStatus(student.getStudentStatus());
        vo.setLoginStatus(student.getLoginStatus());
        return vo;
    }

    private String selectReferrerName(Long referrerId)
    {
        if (referrerId == null)
        {
            return null;
        }
        AdmReferrer referrer = admReferrerService.selectAdmReferrerByReferrerId(referrerId);
        return referrer == null ? null : referrer.getReferrerName();
    }

    private H5StudentLeadVo toLeadVo(AdmLead lead)
    {
        if (lead == null)
        {
            return null;
        }
        H5StudentLeadVo vo = new H5StudentLeadVo();
        vo.setLeadId(lead.getLeadId());
        vo.setSchoolId(lead.getSchoolId());
        vo.setSchoolName(selectSchoolName(lead.getSchoolId()));
        vo.setLeadStatus(lead.getLeadStatus());
        vo.setApplyTime(lead.getApplyTime());
        return vo;
    }

    private String selectSchoolName(Long schoolId)
    {
        if (schoolId == null)
        {
            return null;
        }
        AdmSchool school = admSchoolService.selectAdmSchoolBySchoolId(schoolId);
        return school == null ? null : school.getSchoolName();
    }

    private H5SchoolVo toSchoolVo(AdmSchool school)
    {
        H5SchoolVo vo = new H5SchoolVo();
        vo.setSchoolId(school.getSchoolId());
        vo.setSchoolName(school.getSchoolName());
        vo.setDistrict(school.getDistrict());
        vo.setCoverImage(school.getCoverImage());
        vo.setScoreMin(school.getScoreMin());
        vo.setHotMajors(school.getHotMajors());
        vo.setLodging(school.getLodging());
        vo.setTuitionMin(school.getTuitionMin());
        vo.setTuitionMax(school.getTuitionMax());
        vo.setIntro(school.getIntro());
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
}
