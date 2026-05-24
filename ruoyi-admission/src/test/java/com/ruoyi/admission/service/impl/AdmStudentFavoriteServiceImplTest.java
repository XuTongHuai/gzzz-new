package com.ruoyi.admission.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ruoyi.admission.domain.AdmSchool;
import com.ruoyi.admission.domain.AdmStudentFavorite;
import com.ruoyi.admission.mapper.AdmSchoolMapper;
import com.ruoyi.admission.mapper.AdmStudentFavoriteMapper;
import com.ruoyi.common.exception.ServiceException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;

@ExtendWith(MockitoExtension.class)
class AdmStudentFavoriteServiceImplTest
{
    @Mock
    private AdmStudentFavoriteMapper favoriteMapper;

    @Mock
    private AdmSchoolMapper admSchoolMapper;

    @InjectMocks
    private AdmStudentFavoriteServiceImpl service;

    @Test
    void favoriteSchoolIgnoresDuplicateFavorite()
    {
        AdmSchool school = enabledSchool();
        AdmStudentFavorite existing = new AdmStudentFavorite();
        existing.setFavoriteId(10L);
        existing.setStudentId(100L);
        existing.setSchoolId(9001L);
        when(admSchoolMapper.selectAdmSchoolBySchoolId(9001L)).thenReturn(school);
        when(favoriteMapper.selectByStudentIdAndSchoolId(100L, 9001L)).thenReturn(existing);

        int rows = service.favoriteSchool(100L, 9001L);

        assertEquals(1, rows);
        verify(favoriteMapper, never()).insertAdmStudentFavorite(any());
    }

    @Test
    void favoriteSchoolRejectsDisabledSchool()
    {
        AdmSchool school = new AdmSchool();
        school.setSchoolId(9001L);
        school.setStatus("1");
        when(admSchoolMapper.selectAdmSchoolBySchoolId(9001L)).thenReturn(school);

        ServiceException ex = assertThrows(ServiceException.class, () -> service.favoriteSchool(100L, 9001L));

        assertEquals("学校不存在或已停用", ex.getMessage());
        verify(favoriteMapper, never()).selectByStudentIdAndSchoolId(any(), any());
        verify(favoriteMapper, never()).insertAdmStudentFavorite(any());
    }

    @Test
    void favoriteSchoolInsertsWhenSchoolEnabledAndNotFavorited()
    {
        when(admSchoolMapper.selectAdmSchoolBySchoolId(9001L)).thenReturn(enabledSchool());
        when(favoriteMapper.selectByStudentIdAndSchoolId(100L, 9001L)).thenReturn(null);
        when(favoriteMapper.insertAdmStudentFavorite(any(AdmStudentFavorite.class))).thenReturn(1);

        int rows = service.favoriteSchool(100L, 9001L);

        ArgumentCaptor<AdmStudentFavorite> captor = ArgumentCaptor.forClass(AdmStudentFavorite.class);
        verify(favoriteMapper).insertAdmStudentFavorite(captor.capture());
        AdmStudentFavorite favorite = captor.getValue();
        assertEquals(1, rows);
        assertEquals(100L, favorite.getStudentId());
        assertEquals(9001L, favorite.getSchoolId());
    }

    @Test
    void favoriteSchoolTreatsDuplicateKeyAsSuccess()
    {
        when(admSchoolMapper.selectAdmSchoolBySchoolId(9001L)).thenReturn(enabledSchool());
        when(favoriteMapper.selectByStudentIdAndSchoolId(100L, 9001L)).thenReturn(null);
        when(favoriteMapper.insertAdmStudentFavorite(any(AdmStudentFavorite.class)))
                .thenThrow(new DuplicateKeyException("duplicate favorite"));

        int rows = service.favoriteSchool(100L, 9001L);

        assertEquals(1, rows);
    }

    private AdmSchool enabledSchool()
    {
        AdmSchool school = new AdmSchool();
        school.setSchoolId(9001L);
        school.setStatus("0");
        return school;
    }
}
