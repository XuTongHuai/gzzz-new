package com.ruoyi.admission.domain;

import com.ruoyi.common.core.domain.BaseEntity;

public class AdmStudentFavorite extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long favoriteId;
    private Long studentId;
    private Long schoolId;

    public Long getFavoriteId()
    {
        return favoriteId;
    }

    public void setFavoriteId(Long favoriteId)
    {
        this.favoriteId = favoriteId;
    }

    public Long getStudentId()
    {
        return studentId;
    }

    public void setStudentId(Long studentId)
    {
        this.studentId = studentId;
    }

    public Long getSchoolId()
    {
        return schoolId;
    }

    public void setSchoolId(Long schoolId)
    {
        this.schoolId = schoolId;
    }
}
