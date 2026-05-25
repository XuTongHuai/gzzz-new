package com.ruoyi.web.controller.admission;

import java.util.List;
import java.util.Map;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.admission.domain.AdmStudent;
import com.ruoyi.admission.service.IAdmStudentService;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;

/**
 * Admission student management
 */
@RestController
@RequestMapping("/admission/student")
public class AdmStudentController extends BaseController
{
    @Autowired
    private IAdmStudentService admStudentService;

    @PreAuthorize("@ss.hasPermi('admission:student:list')")
    @GetMapping("/list")
    public TableDataInfo list(AdmStudent admStudent)
    {
        startPage();
        List<AdmStudent> list = admStudentService.selectAdmStudentList(admStudent);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('admission:student:export')")
    @Log(title = "Admission student management", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, AdmStudent admStudent)
    {
        List<AdmStudent> list = admStudentService.selectAdmStudentList(admStudent);
        ExcelUtil<AdmStudent> util = new ExcelUtil<AdmStudent>(AdmStudent.class);
        util.exportExcel(response, list, "student");
    }

    @PreAuthorize("@ss.hasPermi('admission:student:query')")
    @GetMapping(value = "/{studentId}")
    public AjaxResult getInfo(@PathVariable Long studentId)
    {
        return success(admStudentService.selectAdmStudentByStudentId(studentId));
    }

    @PreAuthorize("@ss.hasPermi('admission:student:edit')")
    @Log(title = "Admission student management", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody AdmStudent admStudent)
    {
        admStudent.setUpdateBy(getUsername());
        return toAjax(admStudentService.updateAdmStudent(admStudent));
    }

    @PreAuthorize("@ss.hasPermi('admission:student:edit')")
    @Log(title = "Admission student password reset", businessType = BusinessType.UPDATE, isSaveRequestData = false)
    @PutMapping("/{studentId}/password")
    public AjaxResult resetPassword(@PathVariable Long studentId, @RequestBody Map<String, String> passwordForm)
    {
        return toAjax(admStudentService.resetStudentPasswordByAdmin(studentId, passwordForm.get("passwordHash"), getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('admission:student:edit')")
    @Log(title = "Admission student login status", businessType = BusinessType.UPDATE)
    @PutMapping("/{studentId}/login-status/{loginStatus}")
    public AjaxResult changeLoginStatus(@PathVariable Long studentId, @PathVariable String loginStatus)
    {
        return toAjax(admStudentService.changeLoginStatus(studentId, loginStatus, getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('admission:student:edit')")
    @Log(title = "Admission student management", businessType = BusinessType.UPDATE)
    @PutMapping("/{studentId}/referrer/{referrerId}")
    public AjaxResult changeReferrer(@PathVariable Long studentId, @PathVariable Long referrerId)
    {
        return toAjax(admStudentService.changeReferrer(studentId, referrerId, getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('admission:student:edit')")
    @Log(title = "Admission student management", businessType = BusinessType.UPDATE)
    @PutMapping("/{studentId}/referrer")
    public AjaxResult changeReferrer(@PathVariable Long studentId, @RequestBody(required = false) Map<String, Long> referrerForm)
    {
        Long referrerId = referrerForm == null ? null : referrerForm.get("referrerId");
        return toAjax(admStudentService.changeReferrer(studentId, referrerId, getUsername()));
    }
}
