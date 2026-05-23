package com.ruoyi.admission.service;

import java.util.List;
import com.ruoyi.admission.domain.AdmMajor;

/**
 * 招生专业Service接口
 */
public interface IAdmMajorService
{
    public AdmMajor selectAdmMajorByMajorId(Long majorId);

    public List<AdmMajor> selectAdmMajorList(AdmMajor admMajor);

    public int insertAdmMajor(AdmMajor admMajor);

    public int updateAdmMajor(AdmMajor admMajor);

    public int deleteAdmMajorByMajorId(Long majorId);

    public int deleteAdmMajorByMajorIds(Long[] majorIds);
}
