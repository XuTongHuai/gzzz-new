package com.ruoyi.web.controller.admission;

import java.util.List;
import java.util.Map;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.admission.domain.AdmReferrer;
import com.ruoyi.admission.service.IAdmReferrerService;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;

/**
 * Admission referrer management
 */
@RestController
@RequestMapping("/admission/referrer")
public class AdmReferrerController extends BaseController
{
    @Autowired
    private IAdmReferrerService admReferrerService;

    @PreAuthorize("@ss.hasPermi('admission:referrer:list')")
    @GetMapping("/list")
    public TableDataInfo list(AdmReferrer admReferrer)
    {
        startPage();
        List<AdmReferrer> list = admReferrerService.selectAdmReferrerList(admReferrer);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('admission:referrer:export')")
    @Log(title = "Admission referrer management", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, AdmReferrer admReferrer)
    {
        List<AdmReferrer> list = admReferrerService.selectAdmReferrerList(admReferrer);
        ExcelUtil<AdmReferrer> util = new ExcelUtil<AdmReferrer>(AdmReferrer.class);
        util.exportExcel(response, list, "referrer");
    }

    @PreAuthorize("@ss.hasPermi('admission:referrer:query')")
    @GetMapping(value = "/{referrerId}")
    public AjaxResult getInfo(@PathVariable Long referrerId)
    {
        return success(admReferrerService.selectAdmReferrerByReferrerId(referrerId));
    }

    @PreAuthorize("@ss.hasPermi('admission:referrer:edit')")
    @Log(title = "Admission referrer password reset", businessType = BusinessType.UPDATE, isSaveRequestData = false)
    @PutMapping("/{referrerId}/password")
    public AjaxResult resetPassword(@PathVariable Long referrerId, @RequestBody Map<String, String> passwordForm)
    {
        return toAjax(admReferrerService.resetReferrerPasswordByAdmin(referrerId, passwordForm.get("passwordHash"), getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('admission:referrer:add')")
    @Log(title = "Admission referrer management", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody AdmReferrer admReferrer)
    {
        admReferrer.setCreateBy(getUsername());
        return toAjax(admReferrerService.insertAdmReferrer(admReferrer));
    }

    @PreAuthorize("@ss.hasPermi('admission:referrer:edit')")
    @Log(title = "Admission referrer management", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody AdmReferrer admReferrer)
    {
        admReferrer.setUpdateBy(getUsername());
        return toAjax(admReferrerService.updateAdmReferrer(admReferrer));
    }

    @PreAuthorize("@ss.hasPermi('admission:referrer:remove')")
    @Log(title = "Admission referrer management", businessType = BusinessType.DELETE)
    @DeleteMapping("/{referrerIds}")
    public AjaxResult remove(@PathVariable Long[] referrerIds)
    {
        return toAjax(admReferrerService.deleteAdmReferrerByReferrerIds(referrerIds));
    }
}
