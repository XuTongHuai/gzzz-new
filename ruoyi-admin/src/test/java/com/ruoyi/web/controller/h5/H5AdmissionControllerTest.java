package com.ruoyi.web.controller.h5;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.ruoyi.admission.domain.bo.ApplySchoolBo;
import com.ruoyi.common.exception.ServiceException;
import org.junit.jupiter.api.Test;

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
}
