package com.ruoyi.admission.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.admission.domain.AdmSchool;
import com.ruoyi.admission.domain.AdmStudentFavorite;

public interface AdmStudentFavoriteMapper
{
    AdmStudentFavorite selectByStudentIdAndSchoolId(@Param("studentId") Long studentId, @Param("schoolId") Long schoolId);

    List<AdmSchool> selectFavoriteSchoolsByStudentId(Long studentId);

    int insertAdmStudentFavorite(AdmStudentFavorite favorite);

    int deleteByStudentIdAndSchoolId(@Param("studentId") Long studentId, @Param("schoolId") Long schoolId);

    int countByStudentId(Long studentId);
}
