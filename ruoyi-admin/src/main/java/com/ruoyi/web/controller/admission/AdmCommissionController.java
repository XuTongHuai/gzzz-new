package com.ruoyi.web.controller.admission;

import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.admission.domain.AdmCommission;
import com.ruoyi.admission.service.IAdmCommissionService;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;

/**
 * Admission commission ledger management
 */
@RestController
@RequestMapping("/admission/commission")
public class AdmCommissionController extends BaseController
{
    @Autowired
    private IAdmCommissionService admCommissionService;

    @PreAuthorize("@ss.hasPermi('admission:commission:list')")
    @GetMapping("/list")
    public TableDataInfo list(AdmCommission admCommission)
    {
        startPage();
        List<AdmCommission> list = admCommissionService.selectAdmCommissionList(admCommission);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('admission:commission:export')")
    @Log(title = "Admission commission", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, AdmCommission admCommission)
    {
        List<AdmCommission> list = admCommissionService.selectAdmCommissionList(admCommission);
        ExcelUtil<AdmCommission> util = new ExcelUtil<AdmCommission>(AdmCommission.class);
        util.exportExcel(response, list, "commission");
    }

    @PreAuthorize("@ss.hasPermi('admission:commission:query')")
    @GetMapping(value = "/{commissionId}")
    public AjaxResult getInfo(@PathVariable Long commissionId)
    {
        return success(admCommissionService.selectAdmCommissionByCommissionId(commissionId));
    }

    @PreAuthorize("@ss.hasPermi('admission:commission:edit')")
    @Log(title = "Admission commission", businessType = BusinessType.UPDATE)
    @PutMapping("/{commissionId}/settle")
    public AjaxResult settle(@PathVariable Long commissionId, @RequestBody(required = false) AdmCommission admCommission)
    {
        String settleRemark = admCommission == null ? null : admCommission.getSettleRemark();
        return toAjax(admCommissionService.settle(commissionId, settleRemark, getUsername()));
    }
}
