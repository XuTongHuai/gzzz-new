package com.ruoyi.admission.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import com.ruoyi.admission.domain.AdmSchool;
import com.ruoyi.admission.domain.AdmStudentFavorite;
import com.ruoyi.admission.mapper.AdmSchoolMapper;
import com.ruoyi.admission.mapper.AdmStudentFavoriteMapper;
import com.ruoyi.admission.service.IAdmStudentFavoriteService;
import com.ruoyi.common.exception.ServiceException;

@Service
public class AdmStudentFavoriteServiceImpl implements IAdmStudentFavoriteService
{
    @Autowired
    private AdmStudentFavoriteMapper favoriteMapper;

    @Autowired
    private AdmSchoolMapper admSchoolMapper;

    @Override
    public List<AdmSchool> selectFavoriteSchoolsByStudentId(Long studentId)
    {
        return favoriteMapper.selectFavoriteSchoolsByStudentId(studentId);
    }

    @Override
    public int favoriteSchool(Long studentId, Long schoolId)
    {
        AdmSchool school = admSchoolMapper.selectAdmSchoolBySchoolId(schoolId);
        if (school == null || !"0".equals(school.getStatus()))
        {
            throw new ServiceException("学校不存在或已停用");
        }
        AdmStudentFavorite existing = favoriteMapper.selectByStudentIdAndSchoolId(studentId, schoolId);
        if (existing != null)
        {
            return 1;
        }

        AdmStudentFavorite favorite = new AdmStudentFavorite();
        favorite.setStudentId(studentId);
        favorite.setSchoolId(schoolId);
        try
        {
            return favoriteMapper.insertAdmStudentFavorite(favorite);
        }
        catch (DuplicateKeyException e)
        {
            return 1;
        }
    }

    @Override
    public int cancelFavorite(Long studentId, Long schoolId)
    {
        return favoriteMapper.deleteByStudentIdAndSchoolId(studentId, schoolId);
    }

    @Override
    public int countByStudentId(Long studentId)
    {
        return favoriteMapper.countByStudentId(studentId);
    }

    @Override
    public boolean isFavorite(Long studentId, Long schoolId)
    {
        return favoriteMapper.selectByStudentIdAndSchoolId(studentId, schoolId) != null;
    }
}
