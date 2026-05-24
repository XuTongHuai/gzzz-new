package com.ruoyi.admission.service;

import java.util.List;
import com.ruoyi.admission.domain.AdmSchool;

public interface IAdmStudentFavoriteService
{
    List<AdmSchool> selectFavoriteSchoolsByStudentId(Long studentId);

    int favoriteSchool(Long studentId, Long schoolId);

    int cancelFavorite(Long studentId, Long schoolId);

    int countByStudentId(Long studentId);

    boolean isFavorite(Long studentId, Long schoolId);
}
