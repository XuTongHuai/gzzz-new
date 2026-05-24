package com.ruoyi.web.controller.h5;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.ruoyi.admission.domain.AdmLead;
import com.ruoyi.admission.domain.AdmSchool;
import com.ruoyi.admission.domain.bo.ApplySchoolBo;
import com.ruoyi.admission.service.IAdmLeadService;
import com.ruoyi.admission.service.IAdmReferrerService;
import com.ruoyi.admission.service.IAdmSchoolService;
import com.ruoyi.admission.service.IAdmStudentFavoriteService;
import com.ruoyi.admission.service.IAdmStudentService;
import com.ruoyi.common.constant.HttpStatus;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.web.service.H5StudentTokenService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;

@ExtendWith(MockitoExtension.class)
class H5StudentControllerTest
{
    @Mock
    private H5StudentTokenService h5StudentTokenService;

    @Mock
    private IAdmStudentService admStudentService;

    @Mock
    private IAdmStudentFavoriteService admStudentFavoriteService;

    @Mock
    private IAdmLeadService admLeadService;

    @Mock
    private IAdmSchoolService admSchoolService;

    @Mock
    private IAdmReferrerService admReferrerService;

    @InjectMocks
    private H5StudentController controller;

    @Test
    void applyUsesAuthenticatedStudentIdInsteadOfRequestBodyStudentId()
    {
        MockHttpServletRequest request = new MockHttpServletRequest();
        ApplySchoolBo bo = new ApplySchoolBo();
        bo.setStudentId(999L);
        bo.setSchoolId(9001L);
        bo.setRemark("remark");
        AdmLead lead = new AdmLead();
        lead.setLeadId(1L);
        lead.setSchoolId(9001L);
        lead.setLeadStatus("1");
        AdmSchool school = new AdmSchool();
        school.setSchoolName("Test School");
        when(h5StudentTokenService.requireStudentId(request)).thenReturn(100L);
        when(admLeadService.applySchoolByStudentId(100L, 9001L, "remark")).thenReturn(lead);
        when(admSchoolService.selectAdmSchoolBySchoolId(9001L)).thenReturn(school);

        AjaxResult result = controller.apply(request, bo);

        assertEquals(HttpStatus.SUCCESS, result.get(AjaxResult.CODE_TAG));
        verify(admLeadService).applySchoolByStudentId(100L, 9001L, "remark");
        verify(admLeadService, never()).applySchool(any());
    }

    @Test
    void applyRejectsNullBodyAfterAuthentication()
    {
        MockHttpServletRequest request = new MockHttpServletRequest();
        when(h5StudentTokenService.requireStudentId(request)).thenReturn(100L);

        ServiceException ex = assertThrows(ServiceException.class, () -> controller.apply(request, null));

        assertEquals("报名学校不能为空", ex.getMessage());
        verifyNoInteractions(admLeadService);
    }

    @Test
    void applyRejectsNullSchoolIdAfterAuthentication()
    {
        MockHttpServletRequest request = new MockHttpServletRequest();
        ApplySchoolBo bo = new ApplySchoolBo();
        bo.setStudentId(999L);
        when(h5StudentTokenService.requireStudentId(request)).thenReturn(100L);

        ServiceException ex = assertThrows(ServiceException.class, () -> controller.apply(request, bo));

        assertEquals("报名学校不能为空", ex.getMessage());
        verifyNoInteractions(admLeadService);
    }
}
