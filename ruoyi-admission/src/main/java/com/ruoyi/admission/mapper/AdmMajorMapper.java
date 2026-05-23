package com.ruoyi.admission.mapper;

import java.util.List;
import com.ruoyi.admission.domain.AdmMajor;

/**
 * 招生专业Mapper接口
 */
public interface AdmMajorMapper
{
    public AdmMajor selectAdmMajorByMajorId(Long majorId);

    public List<AdmMajor> selectAdmMajorList(AdmMajor admMajor);

    public int insertAdmMajor(AdmMajor admMajor);

    public int updateAdmMajor(AdmMajor admMajor);

    public int deleteAdmMajorByMajorId(Long majorId);

    public int deleteAdmMajorByMajorIds(Long[] majorIds);
}
