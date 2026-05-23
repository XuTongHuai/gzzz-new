package com.ruoyi.admission.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.admission.domain.AdmMajor;
import com.ruoyi.admission.mapper.AdmMajorMapper;
import com.ruoyi.admission.service.IAdmMajorService;

/**
 * 招生专业Service业务层处理
 */
@Service
public class AdmMajorServiceImpl implements IAdmMajorService
{
    @Autowired
    private AdmMajorMapper admMajorMapper;

    @Override
    public AdmMajor selectAdmMajorByMajorId(Long majorId)
    {
        return admMajorMapper.selectAdmMajorByMajorId(majorId);
    }

    @Override
    public List<AdmMajor> selectAdmMajorList(AdmMajor admMajor)
    {
        return admMajorMapper.selectAdmMajorList(admMajor);
    }

    @Override
    public int insertAdmMajor(AdmMajor admMajor)
    {
        return admMajorMapper.insertAdmMajor(admMajor);
    }

    @Override
    public int updateAdmMajor(AdmMajor admMajor)
    {
        return admMajorMapper.updateAdmMajor(admMajor);
    }

    @Override
    public int deleteAdmMajorByMajorId(Long majorId)
    {
        return admMajorMapper.deleteAdmMajorByMajorId(majorId);
    }

    @Override
    public int deleteAdmMajorByMajorIds(Long[] majorIds)
    {
        return admMajorMapper.deleteAdmMajorByMajorIds(majorIds);
    }
}
