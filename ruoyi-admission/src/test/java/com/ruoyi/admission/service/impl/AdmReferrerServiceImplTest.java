package com.ruoyi.admission.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ruoyi.admission.domain.AdmReferrer;
import com.ruoyi.admission.mapper.AdmReferrerMapper;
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
}
