package com.ruoyi.web.controller.h5;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import com.ruoyi.admission.domain.AdmCommission;
import com.ruoyi.admission.domain.AdmLead;
import com.ruoyi.admission.domain.AdmReferrer;
import com.ruoyi.admission.domain.AdmSchool;
import com.ruoyi.admission.domain.AdmStudent;
import com.ruoyi.admission.domain.vo.H5ReferrerStatsVo;
import com.ruoyi.admission.domain.vo.H5StudentVo;
import com.ruoyi.admission.service.IAdmCommissionService;
import com.ruoyi.admission.service.IAdmLeadService;
import com.ruoyi.admission.service.IAdmReferrerService;
import com.ruoyi.admission.service.IAdmSchoolService;
import com.ruoyi.admission.service.IAdmStudentService;
import com.ruoyi.common.core.domain.AjaxResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class H5ReferrerControllerTest
{
    @Mock
    private IAdmReferrerService admReferrerService;

    @Mock
    private IAdmStudentService admStudentService;

    @Mock
    private IAdmLeadService admLeadService;

    @Mock
    private IAdmSchoolService admSchoolService;

    @Mock
    private IAdmCommissionService admCommissionService;

    @InjectMocks
    private H5ReferrerController controller;

    @Test
    void statsUseCurrentStudentReferrerWhenLeadAndCommissionReferrerAreStale()
    {
        prepareMismatchFixture();

        AjaxResult result = controller.stats(9004L, "GZ000001");

        H5ReferrerStatsVo data = (H5ReferrerStatsVo) result.get(AjaxResult.DATA_TAG);
        assertEquals(Long.valueOf(1L), data.getStudentCount());
        assertEquals(Long.valueOf(1L), data.getApplyCount());
        assertEquals(Long.valueOf(1L), data.getEnrollCount());
        assertEquals(new BigDecimal("3000.00"), data.getEstimatedCommission());
        assertEquals(new BigDecimal("3000.00"), data.getPendingCommission());
        assertEquals(BigDecimal.ZERO, data.getSettledCommission());
    }

    @Test
    @SuppressWarnings("unchecked")
    void studentsIncludeLeadSchoolApplyEnrollAndCommissionByStudentBinding()
    {
        Date applyTime = new Date(1716000000000L);
        Date enrollTime = new Date(1716200000000L);
        prepareMismatchFixture(applyTime, enrollTime);

        AjaxResult result = controller.students(9004L, "GZ000001");

        List<H5StudentVo> data = (List<H5StudentVo>) result.get(AjaxResult.DATA_TAG);
        assertEquals(1, data.size());
        H5StudentVo student = data.get(0);
        assertEquals("许同学", student.getStudentName());
        assertEquals("赣州应用技术职业学校", student.getSchoolName());
        assertEquals("3", student.getLeadStatus());
        assertEquals(applyTime, student.getApplyTime());
        assertEquals(enrollTime, student.getEnrollTime());
        assertEquals(new BigDecimal("3000.00"), student.getCommissionAmount());
        assertEquals("0", student.getCommissionStatus());
    }

    private void prepareMismatchFixture()
    {
        prepareMismatchFixture(new Date(1716000000000L), new Date(1716200000000L));
    }

    private void prepareMismatchFixture(Date applyTime, Date enrollTime)
    {
        AdmReferrer referrer = new AdmReferrer();
        referrer.setReferrerId(9004L);
        referrer.setReferrerName("许老师");
        referrer.setPromoCode("GZ000001");
        referrer.setStatus("0");
        when(admReferrerService.selectAdmReferrerByReferrerId(9004L)).thenReturn(referrer);

        AdmStudent student = new AdmStudent();
        student.setStudentId(9001L);
        student.setStudentName("许同学");
        student.setPhone("13970009001");
        student.setExamScore(365);
        student.setDistrict("章贡区");
        student.setGraduateSchool("章贡测试中学");
        student.setReferrerId(9004L);
        student.setStudentStatus("2");
        when(admStudentService.selectAdmStudentList(any(AdmStudent.class))).thenReturn(List.of(student));

        AdmLead lead = new AdmLead();
        lead.setLeadId(9006L);
        lead.setStudentId(9001L);
        lead.setReferrerId(9001L);
        lead.setSchoolId(9001L);
        lead.setLeadStatus("3");
        lead.setApplyTime(applyTime);
        lead.setEnrollTime(enrollTime);
        when(admLeadService.selectValidLeadByStudentId(9001L)).thenReturn(lead);

        AdmSchool school = new AdmSchool();
        school.setSchoolId(9001L);
        school.setSchoolName("赣州应用技术职业学校");
        when(admSchoolService.selectAdmSchoolBySchoolId(9001L)).thenReturn(school);

        AdmCommission commission = new AdmCommission();
        commission.setLeadId(9006L);
        commission.setStudentId(9001L);
        commission.setReferrerId(9001L);
        commission.setSchoolId(9001L);
        commission.setCommissionAmount(new BigDecimal("3000.00"));
        commission.setCommissionStatus("0");
        when(admCommissionService.selectAdmCommissionByLeadId(9006L)).thenReturn(commission);
    }
}
