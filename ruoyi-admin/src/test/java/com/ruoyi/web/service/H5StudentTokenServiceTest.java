package com.ruoyi.web.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Date;
import java.util.concurrent.TimeUnit;
import com.ruoyi.admission.domain.AdmStudent;
import com.ruoyi.admission.service.IAdmStudentService;
import com.ruoyi.common.constant.HttpStatus;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.web.domain.H5StudentLoginUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class H5StudentTokenServiceTest
{
    private static final String SECRET = "abcdefghijklmnopqrstuvwxyz1234567890abcdefghijklmnopqrstuvwxyz1234567890";

    @Mock
    private RedisCache redisCache;

    @Mock
    private IAdmStudentService admStudentService;

    @InjectMocks
    private H5StudentTokenService service;

    @BeforeEach
    void setUp()
    {
        ReflectionTestUtils.setField(service, "header", "Authorization");
        ReflectionTestUtils.setField(service, "secret", SECRET);
        ReflectionTestUtils.setField(service, "expireTime", 30);
    }

    @Test
    void requireStudentIdRejectsDisabledStudentToken()
    {
        TokenFixture fixture = createStoredToken(100L);
        AdmStudent disabledStudent = normalStudent(100L);
        disabledStudent.setLoginStatus("1");
        when(redisCache.getCacheObject(fixture.tokenKey)).thenReturn(fixture.loginUser);
        when(admStudentService.selectAdmStudentByStudentId(100L)).thenReturn(disabledStudent);

        ServiceException ex = assertThrows(ServiceException.class, () -> service.requireStudentId(fixture.request));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getCode());
    }

    @Test
    void requireStudentIdRejectsTokenCreatedBeforePasswordUpdate()
    {
        TokenFixture fixture = createStoredToken(100L);
        AdmStudent student = normalStudent(100L);
        student.setPwdUpdateTime(new Date(fixture.loginUser.getLoginTime() + 1000));
        when(redisCache.getCacheObject(fixture.tokenKey)).thenReturn(fixture.loginUser);
        when(admStudentService.selectAdmStudentByStudentId(100L)).thenReturn(student);

        ServiceException ex = assertThrows(ServiceException.class, () -> service.requireStudentId(fixture.request));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getCode());
    }

    private TokenFixture createStoredToken(Long studentId)
    {
        AdmStudent student = normalStudent(studentId);
        String jwt = service.createToken(student);

        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<H5StudentLoginUser> loginUserCaptor = ArgumentCaptor.forClass(H5StudentLoginUser.class);
        verify(redisCache).setCacheObject(keyCaptor.capture(), loginUserCaptor.capture(), eq(30), eq(TimeUnit.MINUTES));

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + jwt);
        return new TokenFixture(keyCaptor.getValue(), loginUserCaptor.getValue(), request);
    }

    private AdmStudent normalStudent(Long studentId)
    {
        AdmStudent student = new AdmStudent();
        student.setStudentId(studentId);
        student.setPhone("13870000001");
        student.setLoginStatus("0");
        student.setStudentStatus("0");
        return student;
    }

    private static class TokenFixture
    {
        private final String tokenKey;
        private final H5StudentLoginUser loginUser;
        private final MockHttpServletRequest request;

        private TokenFixture(String tokenKey, H5StudentLoginUser loginUser, MockHttpServletRequest request)
        {
            this.tokenKey = tokenKey;
            this.loginUser = loginUser;
            this.request = request;
        }
    }
}
