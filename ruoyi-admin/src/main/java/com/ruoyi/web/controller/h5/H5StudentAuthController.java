package com.ruoyi.web.controller.h5;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.admission.domain.AdmStudent;
import com.ruoyi.admission.domain.bo.StudentLoginBo;
import com.ruoyi.admission.domain.bo.StudentRegisterBo;
import com.ruoyi.admission.domain.bo.StudentResetPasswordBo;
import com.ruoyi.admission.domain.vo.H5StudentLoginVo;
import com.ruoyi.admission.domain.vo.H5StudentProfileVo;
import com.ruoyi.admission.service.IAdmStudentService;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.web.service.H5StudentTokenService;
import jakarta.servlet.http.HttpServletRequest;

@Anonymous
@RestController
@RequestMapping("/h5/student/auth")
public class H5StudentAuthController extends BaseController
{
    @Autowired
    private IAdmStudentService admStudentService;

    @Autowired
    private H5StudentTokenService h5StudentTokenService;

    @Value("${admission.h5.student.dev-reset-code-enabled:false}")
    private boolean devResetCodeEnabled;

    @PostMapping("/register")
    public AjaxResult register(@RequestBody StudentRegisterBo bo)
    {
        AdmStudent student = admStudentService.registerStudent(bo);
        return success(toLoginVo(student));
    }

    @PostMapping("/login")
    public AjaxResult login(@RequestBody StudentLoginBo bo)
    {
        AdmStudent student = admStudentService.loginStudent(bo);
        return success(toLoginVo(student));
    }

    @PostMapping("/logout")
    public AjaxResult logout(HttpServletRequest request)
    {
        h5StudentTokenService.logout(request);
        return success();
    }

    @PostMapping("/send-reset-code")
    public AjaxResult sendResetCode(@RequestBody StudentResetPasswordBo bo)
    {
        if (!devResetCodeEnabled)
        {
            throw new ServiceException("\u9a8c\u8bc1\u7801\u670d\u52a1\u672a\u914d\u7f6e");
        }
        return success("验证码已发送");
    }

    @PostMapping("/reset-password")
    public AjaxResult resetPassword(@RequestBody StudentResetPasswordBo bo)
    {
        return toAjax(admStudentService.resetStudentPassword(bo));
    }

    private H5StudentLoginVo toLoginVo(AdmStudent student)
    {
        H5StudentLoginVo vo = new H5StudentLoginVo();
        vo.setToken(h5StudentTokenService.createToken(student));
        vo.setStudent(toProfileVo(student));
        return vo;
    }

    private H5StudentProfileVo toProfileVo(AdmStudent student)
    {
        H5StudentProfileVo vo = new H5StudentProfileVo();
        vo.setStudentId(student.getStudentId());
        vo.setStudentName(student.getStudentName());
        vo.setPhoneMasked(maskPhone(student.getPhone()));
        vo.setExamScore(student.getExamScore());
        vo.setDistrict(student.getDistrict());
        vo.setGraduateSchool(student.getGraduateSchool());
        vo.setParentPhone(student.getParentPhone());
        vo.setReferrerId(student.getReferrerId());
        vo.setReferrerName(null);
        vo.setStudentStatus(student.getStudentStatus());
        vo.setLoginStatus(student.getLoginStatus());
        return vo;
    }

    private String maskPhone(String phone)
    {
        if (StringUtils.length(phone) < 7)
        {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }
}
