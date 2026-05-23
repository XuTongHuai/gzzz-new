package com.ruoyi.web.controller.admission;

import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.admission.domain.AdmLead;
import com.ruoyi.admission.service.IAdmLeadService;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;

/**
 * Admission lead workflow management
 */
@RestController
@RequestMapping("/admission/lead")
public class AdmLeadController extends BaseController
{
    @Autowired
    private IAdmLeadService admLeadService;

    @PreAuthorize("@ss.hasPermi('admission:lead:list')")
    @GetMapping("/list")
    public TableDataInfo list(AdmLead admLead)
    {
        startPage();
        List<AdmLead> list = admLeadService.selectAdmLeadList(admLead);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('admission:lead:export')")
    @Log(title = "Admission lead", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, AdmLead admLead)
    {
        List<AdmLead> list = admLeadService.selectAdmLeadList(admLead);
        ExcelUtil<AdmLead> util = new ExcelUtil<AdmLead>(AdmLead.class);
        util.exportExcel(response, list, "lead");
    }

    @PreAuthorize("@ss.hasPermi('admission:lead:query')")
    @GetMapping(value = "/{leadId}")
    public AjaxResult getInfo(@PathVariable Long leadId)
    {
        return success(admLeadService.selectAdmLeadByLeadId(leadId));
    }

    @PreAuthorize("@ss.hasPermi('admission:lead:edit')")
    @Log(title = "Admission lead", businessType = BusinessType.UPDATE)
    @PutMapping("/{leadId}/push")
    public AjaxResult push(@PathVariable Long leadId)
    {
        return toAjax(admLeadService.markPushed(leadId, getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('admission:lead:edit')")
    @Log(title = "Admission lead", businessType = BusinessType.UPDATE)
    @PutMapping("/{leadId}/enroll")
    public AjaxResult enroll(@PathVariable Long leadId)
    {
        return toAjax(admLeadService.markEnrolled(leadId, getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('admission:lead:edit')")
    @Log(title = "Admission lead", businessType = BusinessType.UPDATE)
    @PutMapping("/{leadId}/invalid")
    public AjaxResult invalid(@PathVariable Long leadId)
    {
        return toAjax(admLeadService.markInvalid(leadId, getUsername()));
    }
}
