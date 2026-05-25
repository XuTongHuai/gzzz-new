package com.ruoyi.web.controller.h5;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.admission.domain.AdmMajor;
import com.ruoyi.admission.domain.AdmSchool;
import com.ruoyi.admission.domain.AdmStudent;
import com.ruoyi.admission.domain.bo.ApplySchoolBo;
import com.ruoyi.admission.domain.bo.SchoolRecommendBo;
import com.ruoyi.admission.domain.bo.StudentRegisterBo;
import com.ruoyi.admission.domain.vo.H5MajorVo;
import com.ruoyi.admission.domain.vo.H5SchoolVo;
import com.ruoyi.admission.domain.vo.H5StudentVo;
import com.ruoyi.admission.service.IAdmMajorService;
import com.ruoyi.admission.service.IAdmSchoolService;
import com.ruoyi.admission.service.IAdmStudentService;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysDictData;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.service.ISysDictTypeService;

/**
 * Public H5 admission APIs.
 */
@Anonymous
@RestController
@RequestMapping("/h5/admission")
public class H5AdmissionController extends BaseController
{
    private static final String NORMAL_STATUS = "0";

    @Autowired
    private IAdmStudentService admStudentService;

    @Autowired
    private IAdmSchoolService admSchoolService;

    @Autowired
    private IAdmMajorService admMajorService;

    @Autowired
    private ISysDictTypeService dictTypeService;

    @PostMapping("/student/register")
    public AjaxResult register(@RequestBody StudentRegisterBo bo)
    {
        return success(toStudentVo(admStudentService.registerByPromoCode(bo)));
    }

    @GetMapping("/schools")
    public AjaxResult schools()
    {
        return success(selectEnabledSchools().stream()
                .map(this::toSchoolVo)
                .collect(Collectors.toList()));
    }

    @GetMapping("/dicts/{dictType}")
    public AjaxResult dicts(@PathVariable String dictType)
    {
        List<SysDictData> data = dictTypeService.selectDictDataByType(dictType);
        if (data == null)
        {
            data = new ArrayList<>();
        }
        return success(data);
    }

    @GetMapping("/schools/{schoolId}")
    public AjaxResult schoolDetail(@PathVariable Long schoolId)
    {
        AdmSchool school = admSchoolService.selectAdmSchoolBySchoolId(schoolId);
        if (school == null || !NORMAL_STATUS.equals(school.getStatus()))
        {
            throw new ServiceException("School is unavailable");
        }
        H5SchoolVo vo = toSchoolVo(school);
        vo.setMajors(selectEnabledMajors(school.getSchoolId()).stream()
                .map(this::toMajorVo)
                .collect(Collectors.toList()));
        return success(vo);
    }

    @PostMapping("/schools/recommend")
    public AjaxResult recommend(@RequestBody SchoolRecommendBo bo)
    {
        enrichRecommendBo(bo);
        List<H5SchoolVo> schools = selectEnabledSchools().stream()
                .map(school -> scoreSchool(school, bo))
                .sorted(Comparator.comparing(H5SchoolVo::getMatchScore, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(H5SchoolVo::getSchoolId, Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
        return success(schools);
    }

    @PostMapping("/apply")
    public AjaxResult apply(@RequestBody ApplySchoolBo bo)
    {
        throw new ServiceException("请登录后报名");
    }

    private List<AdmSchool> selectEnabledSchools()
    {
        AdmSchool query = new AdmSchool();
        query.setStatus(NORMAL_STATUS);
        return admSchoolService.selectAdmSchoolList(query);
    }

    private void enrichRecommendBo(SchoolRecommendBo bo)
    {
        if (bo == null || bo.getStudentId() == null)
        {
            return;
        }
        AdmStudent student = admStudentService.selectAdmStudentByStudentId(bo.getStudentId());
        if (student == null)
        {
            return;
        }
        if (bo.getExamScore() == null)
        {
            bo.setExamScore(student.getExamScore());
        }
        if (StringUtils.isBlank(bo.getDistrict()))
        {
            bo.setDistrict(student.getDistrict());
        }
    }

    private H5SchoolVo scoreSchool(AdmSchool school, SchoolRecommendBo bo)
    {
        H5SchoolVo vo = toSchoolVo(school);
        int score = 0;
        List<String> matchTexts = new ArrayList<>();

        if (school.getScoreMin() == null || (bo != null && bo.getExamScore() != null && bo.getExamScore() >= school.getScoreMin()))
        {
            score += 40;
            matchTexts.add("score");
        }
        if (bo != null && StringUtils.isNotBlank(bo.getDistrict()) && StringUtils.equals(bo.getDistrict(), school.getDistrict()))
        {
            score += 20;
            matchTexts.add("district");
        }
        if (bo != null && StringUtils.isNotBlank(bo.getLodgingNeed()) && StringUtils.equals(bo.getLodgingNeed(), school.getLodging()))
        {
            score += 15;
            matchTexts.add("lodging");
        }
        if (bo != null && bo.getTuitionBudget() != null && school.getTuitionMax() != null
                && school.getTuitionMax().compareTo(bo.getTuitionBudget()) <= 0)
        {
            score += 15;
            matchTexts.add("tuition");
        }
        if (matchesMajorDirection(school.getSchoolId(), bo))
        {
            score += 10;
            matchTexts.add("major");
        }

        vo.setMatchScore(score);
        vo.setMatchText(StringUtils.join(matchTexts, ","));
        return vo;
    }

    private boolean matchesMajorDirection(Long schoolId, SchoolRecommendBo bo)
    {
        if (schoolId == null || bo == null || StringUtils.isBlank(bo.getMajorDirection()))
        {
            return false;
        }
        AdmMajor query = new AdmMajor();
        query.setSchoolId(schoolId);
        query.setStatus(NORMAL_STATUS);
        query.setMajorDirection(bo.getMajorDirection());
        return !admMajorService.selectAdmMajorList(query).isEmpty();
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

    private List<AdmMajor> selectEnabledMajors(Long schoolId)
    {
        AdmMajor query = new AdmMajor();
        query.setSchoolId(schoolId);
        query.setStatus(NORMAL_STATUS);
        return admMajorService.selectAdmMajorList(query);
    }

    private H5MajorVo toMajorVo(AdmMajor major)
    {
        H5MajorVo vo = new H5MajorVo();
        vo.setMajorId(major.getMajorId());
        vo.setMajorName(major.getMajorName());
        vo.setMajorDirection(major.getMajorDirection());
        vo.setIntro(major.getIntro());
        vo.setHotFlag(major.getHotFlag());
        return vo;
    }

    private H5StudentVo toStudentVo(AdmStudent student)
    {
        H5StudentVo vo = new H5StudentVo();
        vo.setStudentId(student.getStudentId());
        vo.setStudentName(student.getStudentName());
        vo.setPhoneMasked(maskPhone(student.getPhone()));
        vo.setExamScore(student.getExamScore());
        vo.setDistrict(student.getDistrict());
        vo.setGraduateSchool(student.getGraduateSchool());
        vo.setStudentStatus(student.getStudentStatus());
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
