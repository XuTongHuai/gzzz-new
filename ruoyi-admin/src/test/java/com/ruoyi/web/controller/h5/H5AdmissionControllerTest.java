package com.ruoyi.web.controller.h5;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import com.ruoyi.admission.domain.bo.ApplySchoolBo;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysDictData;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.service.ISysDictTypeService;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class H5AdmissionControllerTest
{
    @Test
    void anonymousApplyRequiresLogin()
    {
        H5AdmissionController controller = new H5AdmissionController();
        ApplySchoolBo bo = new ApplySchoolBo();
        bo.setStudentId(999L);
        bo.setSchoolId(9001L);

        ServiceException ex = assertThrows(ServiceException.class, () -> controller.apply(bo));

        assertEquals("请登录后报名", ex.getMessage());
    }

    @Test
    void anonymousApplyWithNullBodyRequiresLogin()
    {
        H5AdmissionController controller = new H5AdmissionController();

        ServiceException ex = assertThrows(ServiceException.class, () -> controller.apply(null));

        assertEquals("请登录后报名", ex.getMessage());
    }

    @Test
    @SuppressWarnings("unchecked")
    void dictsReturnsSystemDictDataByType()
    {
        H5AdmissionController controller = new H5AdmissionController();
        ISysDictTypeService dictTypeService = mock(ISysDictTypeService.class);
        SysDictData district = new SysDictData();
        district.setDictLabel("章贡区");
        district.setDictValue("章贡区");
        when(dictTypeService.selectDictDataByType("adm_ganzhou_district")).thenReturn(List.of(district));
        ReflectionTestUtils.setField(controller, "dictTypeService", dictTypeService);

        AjaxResult result = controller.dicts("adm_ganzhou_district");

        List<SysDictData> data = (List<SysDictData>) result.get(AjaxResult.DATA_TAG);
        assertEquals(1, data.size());
        assertEquals("章贡区", data.get(0).getDictLabel());
        assertEquals("章贡区", data.get(0).getDictValue());
    }
}
