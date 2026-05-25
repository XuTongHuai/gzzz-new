package com.ruoyi.admission.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ruoyi.admission.domain.AdmReferrer;
import com.ruoyi.admission.mapper.AdmReferrerMapper;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AdmReferrerServiceImplTest
{
    @Mock
    private AdmReferrerMapper admReferrerMapper;

    @InjectMocks
    private AdmReferrerServiceImpl service;

    private AdmReferrer referrer;

    @BeforeEach
    void setUp()
    {
        referrer = new AdmReferrer();
        referrer.setReferrerName("test-referrer");
        referrer.setPhone("13870000001");
        referrer.setStatus("0");
    }

    @Test
    void insertGeneratesSequentialPromoCodeAndIgnoresManualInput()
    {
        referrer.setPromoCode("MANUAL001");
        when(admReferrerMapper.selectMaxPromoCodeSequence()).thenReturn(0L);
        when(admReferrerMapper.checkPhoneUnique("13870000001")).thenReturn(null);
        when(admReferrerMapper.checkPromoCodeUnique("GZ000001")).thenReturn(null);
        when(admReferrerMapper.insertAdmReferrer(any(AdmReferrer.class))).thenReturn(1);

        int rows = service.insertAdmReferrer(referrer);

        ArgumentCaptor<AdmReferrer> captor = ArgumentCaptor.forClass(AdmReferrer.class);
        verify(admReferrerMapper).insertAdmReferrer(captor.capture());
        assertEquals(1, rows);
        assertEquals("GZ000001", captor.getValue().getPromoCode());
        assertNotNull(captor.getValue().getPasswordHash());
        assertTrue(SecurityUtils.matchesPassword("000001", captor.getValue().getPasswordHash()));
    }

    @Test
    void insertSkipsExistingSequentialPromoCode()
    {
        when(admReferrerMapper.selectMaxPromoCodeSequence()).thenReturn(12L);
        when(admReferrerMapper.checkPhoneUnique("13870000001")).thenReturn(null);
        when(admReferrerMapper.checkPromoCodeUnique("GZ000013")).thenReturn(new AdmReferrer());
        when(admReferrerMapper.checkPromoCodeUnique("GZ000014")).thenReturn(null);
        when(admReferrerMapper.insertAdmReferrer(any(AdmReferrer.class))).thenReturn(1);

        service.insertAdmReferrer(referrer);

        ArgumentCaptor<AdmReferrer> captor = ArgumentCaptor.forClass(AdmReferrer.class);
        verify(admReferrerMapper).insertAdmReferrer(captor.capture());
        assertEquals("GZ000014", captor.getValue().getPromoCode());
    }

    @Test
    void updateDoesNotPersistSubmittedPromoCode()
    {
        referrer.setReferrerId(100L);
        referrer.setPromoCode("GZ999999");
        when(admReferrerMapper.checkPhoneUnique("13870000001")).thenReturn(null);
        when(admReferrerMapper.updateAdmReferrer(any(AdmReferrer.class))).thenReturn(1);

        int rows = service.updateAdmReferrer(referrer);

        ArgumentCaptor<AdmReferrer> captor = ArgumentCaptor.forClass(AdmReferrer.class);
        verify(admReferrerMapper).updateAdmReferrer(captor.capture());
        verify(admReferrerMapper, never()).checkPromoCodeUnique(any());
        assertEquals(1, rows);
        assertEquals(null, captor.getValue().getPromoCode());
    }

    @Test
    void resetReferrerPasswordByAdminEncryptsPasswordAndUpdatesAuditUser()
    {
        referrer.setReferrerId(100L);
        when(admReferrerMapper.selectAdmReferrerByReferrerId(100L)).thenReturn(referrer);
        when(admReferrerMapper.updateReferrerPassword(eq(100L), any(String.class), eq("admin"))).thenReturn(1);

        int rows = service.resetReferrerPasswordByAdmin(100L, "newpass123", "admin");

        ArgumentCaptor<String> passwordCaptor = ArgumentCaptor.forClass(String.class);
        verify(admReferrerMapper).updateReferrerPassword(eq(100L), passwordCaptor.capture(), eq("admin"));
        assertEquals(1, rows);
        assertTrue(SecurityUtils.matchesPassword("newpass123", passwordCaptor.getValue()));
    }

    @Test
    void loginAcceptsPhoneAccountAndPassword()
    {
        referrer.setReferrerId(100L);
        referrer.setPromoCode("GZ000100");
        referrer.setPasswordHash(SecurityUtils.encryptPassword("secret123"));
        when(admReferrerMapper.selectAdmReferrerByPhone("13870000001")).thenReturn(referrer);

        AdmReferrer actual = service.loginReferrer("13870000001", "secret123");

        assertEquals(100L, actual.getReferrerId());
        verify(admReferrerMapper, never()).selectAdmReferrerByPromoCode(any());
    }

    @Test
    void loginAcceptsPromoCodeAccountAndPassword()
    {
        referrer.setReferrerId(101L);
        referrer.setPromoCode("GZ000101");
        referrer.setPasswordHash(SecurityUtils.encryptPassword("secret123"));
        when(admReferrerMapper.selectAdmReferrerByPhone("GZ000101")).thenReturn(null);
        when(admReferrerMapper.selectAdmReferrerByPromoCode("GZ000101")).thenReturn(referrer);

        AdmReferrer actual = service.loginReferrer("GZ000101", "secret123");

        assertEquals(101L, actual.getReferrerId());
    }

    @Test
    void loginAllowsLegacyInitialPasswordWhenHashIsBlank()
    {
        referrer.setReferrerId(102L);
        referrer.setPromoCode("GZ000102");
        referrer.setPasswordHash("");
        when(admReferrerMapper.selectAdmReferrerByPhone("13870000001")).thenReturn(referrer);

        AdmReferrer actual = service.loginReferrer("13870000001", "000001");

        assertEquals(102L, actual.getReferrerId());
    }

    @Test
    void loginRejectsWrongPassword()
    {
        referrer.setPasswordHash(SecurityUtils.encryptPassword("secret123"));
        when(admReferrerMapper.selectAdmReferrerByPhone("13870000001")).thenReturn(referrer);

        ServiceException ex = assertThrows(ServiceException.class, () -> service.loginReferrer("13870000001", "badpwd"));

        assertEquals("账号或密码错误", ex.getMessage());
    }
}
