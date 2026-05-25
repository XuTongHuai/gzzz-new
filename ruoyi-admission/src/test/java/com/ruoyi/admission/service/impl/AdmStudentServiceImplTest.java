package com.ruoyi.admission.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class AdmStudentServiceImplTest
{
    @Mock
    private AdmStudentMapper admStudentMapper;

    @Mock
    private AdmReferrerMapper admReferrerMapper;

    @Mock
    private AdmLeadMapper admLeadMapper;

    @Mock
    private AdmCommissionMapper admCommissionMapper;

    @InjectMocks
    private AdmStudentServiceImpl service;

    private AdmReferrer normalReferrer;

    @BeforeEach
    void setUp()
    {
        normalReferrer = new AdmReferrer();
        normalReferrer.setReferrerId(200L);
        normalReferrer.setReferrerName("测试介绍人");
        normalReferrer.setPromoCode("GZTEST001");
        normalReferrer.setStatus("0");
    }

    @Test
    void registerStudentAllowsEmptyPromoCodeAndStoresPasswordHash()
    {
        StudentRegisterBo bo = validRegisterBo();
        bo.setPromoCode("");

        when(admStudentMapper.selectAdmStudentByPhone("13870000001")).thenReturn(null);
        when(admStudentMapper.insertAdmStudent(any(AdmStudent.class))).thenAnswer(invocation -> {
            AdmStudent student = invocation.getArgument(0);
            student.setStudentId(100L);
            return 1;
        });

        AdmStudent result = service.registerStudent(bo);

        assertEquals(100L, result.getStudentId());
        assertEquals("张三", result.getStudentName());
        assertEquals("13870000001", result.getPhone());
        assertEquals(Integer.valueOf(360), result.getExamScore());
        assertEquals("章贡区", result.getDistrict());
        assertNull(result.getReferrerId());
        assertEquals("0", result.getStudentStatus());
        assertEquals("0", result.getLoginStatus());
        assertEquals("h5", result.getRegisterSource());
        assertTrue(SecurityUtils.matchesPassword("abc12345", result.getPasswordHash()));
        verify(admReferrerMapper, never()).selectAdmReferrerByPromoCode(any());
    }

    @Test
    void registerStudentRejectsDuplicatePhone()
    {
        StudentRegisterBo bo = validRegisterBo();

        AdmStudent existing = new AdmStudent();
        existing.setStudentId(100L);
        when(admStudentMapper.selectAdmStudentByPhone("13870000001")).thenReturn(existing);

        ServiceException ex = assertThrows(ServiceException.class, () -> service.registerStudent(bo));
        assertEquals("手机号已注册，请直接登录", ex.getMessage());
        verify(admStudentMapper, never()).insertAdmStudent(any());
    }

    @Test
    void loginRejectsWrongPassword()
    {
        AdmStudent student = loginReadyStudent();
        when(admStudentMapper.selectAdmStudentByPhone("13870000001")).thenReturn(student);

        StudentLoginBo bo = new StudentLoginBo();
        bo.setPhone("13870000001");
        bo.setPassword("wrong-password");

        ServiceException ex = assertThrows(ServiceException.class, () -> service.loginStudent(bo));
        assertEquals("手机号或密码错误", ex.getMessage());
        verify(admStudentMapper, never()).updateStudentLoginInfo(any());
    }

    @Test
    void loginRejectsDisabledStudent()
    {
        AdmStudent student = loginReadyStudent();
        student.setLoginStatus("1");
        when(admStudentMapper.selectAdmStudentByPhone("13870000001")).thenReturn(student);

        StudentLoginBo bo = new StudentLoginBo();
        bo.setPhone("13870000001");
        bo.setPassword("right-password");

        ServiceException ex = assertThrows(ServiceException.class, () -> service.loginStudent(bo));
        assertEquals("账号已被禁用", ex.getMessage());
        verify(admStudentMapper, never()).updateStudentLoginInfo(any());
    }

    @Test
    void loginUpdatesLoginInfoWhenPasswordMatches()
    {
        AdmStudent student = loginReadyStudent();
        when(admStudentMapper.selectAdmStudentByPhone("13870000001")).thenReturn(student);

        StudentLoginBo bo = new StudentLoginBo();
        bo.setPhone("13870000001");
        bo.setPassword("right-password");

        AdmStudent result = service.loginStudent(bo);

        assertSame(student, result);
        verify(admStudentMapper).updateStudentLoginInfo(100L);
    }

    @Test
    void updateStudentProfileOnlyUpdatesProfileFields()
    {
        AdmStudent existing = new AdmStudent();
        existing.setStudentId(100L);
        existing.setPhone("13870000001");
        existing.setReferrerId(200L);
        existing.setPasswordHash("old-hash");

        AdmStudent updated = new AdmStudent();
        updated.setStudentId(100L);
        updated.setStudentName("李四");
        updated.setPhone("13870000001");
        updated.setReferrerId(200L);
        when(admStudentMapper.selectAdmStudentByStudentId(100L)).thenReturn(existing, updated);

        StudentProfileBo bo = new StudentProfileBo();
        bo.setStudentName("李四");
        bo.setExamScore(420);
        bo.setDistrict("南康区");
        bo.setGraduateSchool("南康中学");
        bo.setParentPhone("13970000002");

        AdmStudent result = service.updateStudentProfile(100L, bo);

        ArgumentCaptor<AdmStudent> captor = ArgumentCaptor.forClass(AdmStudent.class);
        verify(admStudentMapper).updateAdmStudent(captor.capture());
        AdmStudent update = captor.getValue();
        assertEquals(100L, update.getStudentId());
        assertEquals("李四", update.getStudentName());
        assertEquals(Integer.valueOf(420), update.getExamScore());
        assertEquals("南康区", update.getDistrict());
        assertEquals("南康中学", update.getGraduateSchool());
        assertEquals("13970000002", update.getParentPhone());
        assertNull(update.getPhone());
        assertNull(update.getReferrerId());
        assertNull(update.getPasswordHash());
        assertSame(updated, result);
    }

    @Test
    void bindReferrerOnlyWhenStudentHasNoReferrer()
    {
        AdmStudent student = new AdmStudent();
        student.setStudentId(100L);
        student.setReferrerId(null);
        AdmStudent boundStudent = new AdmStudent();
        boundStudent.setStudentId(100L);
        boundStudent.setReferrerId(200L);
        when(admStudentMapper.selectAdmStudentByStudentId(100L)).thenReturn(student, boundStudent);
        when(admReferrerMapper.selectAdmReferrerByPromoCode("GZTEST001")).thenReturn(normalReferrer);
        when(admStudentMapper.bindStudentReferrerIfAbsent(100L, 200L, "h5_student")).thenReturn(1);

        StudentBindReferrerBo bo = new StudentBindReferrerBo();
        bo.setPromoCode("GZTEST001");
        AdmStudent result = service.bindReferrer(100L, bo);

        assertSame(boundStudent, result);
        assertEquals(200L, result.getReferrerId());
        verify(admStudentMapper).bindStudentReferrerIfAbsent(100L, 200L, "h5_student");
        verify(admStudentMapper, never()).updateStudentReferrer(any(), any(), any());
    }

    @Test
    void bindReferrerRejectsConcurrentAlreadyBoundUpdate()
    {
        AdmStudent student = new AdmStudent();
        student.setStudentId(100L);
        student.setReferrerId(null);
        when(admStudentMapper.selectAdmStudentByStudentId(100L)).thenReturn(student);
        when(admReferrerMapper.selectAdmReferrerByPromoCode("GZTEST001")).thenReturn(normalReferrer);
        when(admStudentMapper.bindStudentReferrerIfAbsent(100L, 200L, "h5_student")).thenReturn(0);

        StudentBindReferrerBo bo = new StudentBindReferrerBo();
        bo.setPromoCode("GZTEST001");

        ServiceException ex = assertThrows(ServiceException.class, () -> service.bindReferrer(100L, bo));
        assertEquals("学生已绑定推荐人", ex.getMessage());
        verify(admStudentMapper).bindStudentReferrerIfAbsent(100L, 200L, "h5_student");
        verify(admStudentMapper, never()).updateStudentReferrer(any(), any(), any());
    }

    @Test
    void bindReferrerRejectsAlreadyBoundStudent()
    {
        AdmStudent student = new AdmStudent();
        student.setStudentId(100L);
        student.setReferrerId(201L);
        when(admStudentMapper.selectAdmStudentByStudentId(100L)).thenReturn(student);

        StudentBindReferrerBo bo = new StudentBindReferrerBo();
        bo.setPromoCode("GZTEST001");

        ServiceException ex = assertThrows(ServiceException.class, () -> service.bindReferrer(100L, bo));
        assertEquals("学生已绑定推荐人", ex.getMessage());
        verify(admReferrerMapper, never()).selectAdmReferrerByPromoCode(any());
        verify(admStudentMapper, never()).bindStudentReferrerIfAbsent(any(), any(), any());
        verify(admStudentMapper, never()).updateStudentReferrer(any(), any(), any());
    }

    @Test
    void resetStudentPasswordUpdatesPasswordHash()
    {
        ReflectionTestUtils.setField(service, "devResetCodeEnabled", true);
        AdmStudent student = new AdmStudent();
        student.setStudentId(100L);
        when(admStudentMapper.selectAdmStudentByPhone("13870000001")).thenReturn(student);
        when(admStudentMapper.updateStudentPassword(eq(100L), any(), eq("h5_student_reset"))).thenReturn(1);

        StudentResetPasswordBo bo = new StudentResetPasswordBo();
        bo.setPhone("13870000001");
        bo.setCode("123456");
        bo.setPassword("new-password");

        int rows = service.resetStudentPassword(bo);

        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(admStudentMapper).updateStudentPassword(eq(100L), captor.capture(), eq("h5_student_reset"));
        assertEquals(1, rows);
        assertTrue(SecurityUtils.matchesPassword("new-password", captor.getValue()));
    }

    @Test
    void resetStudentPasswordRejectsFixedCodeWhenDevResetCodeDisabled()
    {
        StudentResetPasswordBo bo = new StudentResetPasswordBo();
        bo.setPhone("13870000001");
        bo.setCode("123456");
        bo.setPassword("new-password");

        ServiceException ex = assertThrows(ServiceException.class, () -> service.resetStudentPassword(bo));

        assertEquals("\u9a8c\u8bc1\u7801\u670d\u52a1\u672a\u542f\u7528", ex.getMessage());
        verify(admStudentMapper, never()).selectAdmStudentByPhone(any());
        verify(admStudentMapper, never()).updateStudentPassword(any(), any(), any());
    }

    @Test
    void resetStudentPasswordRejectsWrongCode()
    {
        ReflectionTestUtils.setField(service, "devResetCodeEnabled", true);
        StudentResetPasswordBo bo = new StudentResetPasswordBo();
        bo.setPhone("13870000001");
        bo.setCode("000000");
        bo.setPassword("new-password");

        ServiceException ex = assertThrows(ServiceException.class, () -> service.resetStudentPassword(bo));
        assertEquals("验证码不正确", ex.getMessage());
        verify(admStudentMapper, never()).selectAdmStudentByPhone(any());
        verify(admStudentMapper, never()).updateStudentPassword(any(), any(), any());
    }

    @Test
    void resetStudentPasswordByAdminRejectsBlankPassword()
    {
        AdmStudent student = new AdmStudent();
        student.setStudentId(100L);
        when(admStudentMapper.selectAdmStudentByStudentId(100L)).thenReturn(student);

        ServiceException ex = assertThrows(ServiceException.class,
                () -> service.resetStudentPasswordByAdmin(100L, " ", "admin"));
        assertEquals("新密码不能为空", ex.getMessage());
        verify(admStudentMapper, never()).updateStudentPassword(any(), any(), any());
    }

    @Test
    void resetStudentPasswordByAdminWritesUpdateBy()
    {
        AdmStudent student = new AdmStudent();
        student.setStudentId(100L);
        when(admStudentMapper.selectAdmStudentByStudentId(100L)).thenReturn(student);
        when(admStudentMapper.updateStudentPassword(eq(100L), any(), eq("admin"))).thenReturn(1);

        int rows = service.resetStudentPasswordByAdmin(100L, "new-password", "admin");

        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(admStudentMapper).updateStudentPassword(eq(100L), captor.capture(), eq("admin"));
        assertEquals(1, rows);
        assertTrue(SecurityUtils.matchesPassword("new-password", captor.getValue()));
    }

    @Test
    void changeLoginStatusUpdatesAllowedStatus()
    {
        AdmStudent student = new AdmStudent();
        student.setStudentId(100L);
        when(admStudentMapper.selectAdmStudentByStudentId(100L)).thenReturn(student);
        when(admStudentMapper.updateStudentLoginStatus(100L, "1", "admin")).thenReturn(1);

        int rows = service.changeLoginStatus(100L, "1", "admin");

        assertEquals(1, rows);
        verify(admStudentMapper).updateStudentLoginStatus(100L, "1", "admin");
    }

    @Test
    void changeLoginStatusRejectsInvalidStatus()
    {
        AdmStudent student = new AdmStudent();
        student.setStudentId(100L);
        when(admStudentMapper.selectAdmStudentByStudentId(100L)).thenReturn(student);

        ServiceException ex = assertThrows(ServiceException.class, () -> service.changeLoginStatus(100L, "2", "admin"));
        assertEquals("登录状态不正确", ex.getMessage());
        verify(admStudentMapper, never()).updateStudentLoginStatus(any(), any(), any());
    }

    @Test
    void changeReferrerAllowsClearingReferrer()
    {
        AdmStudent student = new AdmStudent();
        student.setStudentId(100L);
        student.setReferrerId(200L);
        when(admStudentMapper.selectAdmStudentByStudentId(100L)).thenReturn(student);
        when(admStudentMapper.updateStudentReferrer(100L, null, "admin")).thenReturn(1);

        int rows = service.changeReferrer(100L, null, "admin");

        assertEquals(1, rows);
        verify(admReferrerMapper, never()).selectAdmReferrerByReferrerId(any());
        verify(admStudentMapper).updateStudentReferrer(100L, null, "admin");
        verify(admLeadMapper).updateUnsettledLeadReferrerByStudentId(100L, null, "admin");
        verify(admCommissionMapper).updatePendingCommissionReferrerByStudentId(100L, null, "admin");
    }

    @Test
    void changeReferrerSyncsUnsettledLeadAndPendingCommissionOwner()
    {
        AdmStudent student = new AdmStudent();
        student.setStudentId(100L);
        student.setReferrerId(201L);
        when(admStudentMapper.selectAdmStudentByStudentId(100L)).thenReturn(student);
        when(admReferrerMapper.selectAdmReferrerByReferrerId(200L)).thenReturn(normalReferrer);
        when(admStudentMapper.updateStudentReferrer(100L, 200L, "admin")).thenReturn(1);

        int rows = service.changeReferrer(100L, 200L, "admin");

        assertEquals(1, rows);
        verify(admStudentMapper).updateStudentReferrer(100L, 200L, "admin");
        verify(admLeadMapper).updateUnsettledLeadReferrerByStudentId(100L, 200L, "admin");
        verify(admCommissionMapper).updatePendingCommissionReferrerByStudentId(100L, 200L, "admin");
    }

    private StudentRegisterBo validRegisterBo()
    {
        StudentRegisterBo bo = new StudentRegisterBo();
        bo.setPhone("13870000001");
        bo.setPassword("abc12345");
        bo.setStudentName("张三");
        bo.setExamScore(360);
        bo.setDistrict("章贡区");
        bo.setGraduateSchool("赣州中学");
        bo.setParentPhone("13970000001");
        return bo;
    }

    private AdmStudent loginReadyStudent()
    {
        AdmStudent student = new AdmStudent();
        student.setStudentId(100L);
        student.setPhone("13870000001");
        student.setPasswordHash(SecurityUtils.encryptPassword("right-password"));
        student.setLoginStatus("0");
        student.setStudentStatus("0");
        return student;
    }
}
