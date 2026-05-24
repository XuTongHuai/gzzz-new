package com.ruoyi.web.controller.h5;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.ruoyi.admission.domain.bo.StudentResetPasswordBo;
import com.ruoyi.admission.service.IAdmStudentService;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.web.service.H5StudentTokenService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class H5StudentAuthControllerTest
{
    @Mock
    private IAdmStudentService admStudentService;

    @Mock
    private H5StudentTokenService h5StudentTokenService;

    @InjectMocks
    private H5StudentAuthController controller;

    @Test
    void sendResetCodeRejectsWhenDevResetCodeDisabled()
    {
        StudentResetPasswordBo bo = new StudentResetPasswordBo();
        bo.setPhone("13870000001");

        ServiceException ex = assertThrows(ServiceException.class, () -> controller.sendResetCode(bo));

        assertEquals("\u9a8c\u8bc1\u7801\u670d\u52a1\u672a\u914d\u7f6e", ex.getMessage());
    }
}
