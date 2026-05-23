package com.ruoyi.web.controller.admission;

import java.util.List;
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
import com.ruoyi.admission.domain.AdmMajor;
import com.ruoyi.admission.service.IAdmMajorService;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;

/**
 * 招生专业管理
 */
@RestController
@RequestMapping("/admission/major")
public class AdmMajorController extends BaseController
{
    @Autowired
    private IAdmMajorService admMajorService;

    @PreAuthorize("@ss.hasPermi('admission:major:list')")
    @GetMapping("/list")
    public TableDataInfo list(AdmMajor admMajor)
    {
        startPage();
        List<AdmMajor> list = admMajorService.selectAdmMajorList(admMajor);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('admission:major:export')")
    @Log(title = "招生专业管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, AdmMajor admMajor)
    {
        List<AdmMajor> list = admMajorService.selectAdmMajorList(admMajor);
        ExcelUtil<AdmMajor> util = new ExcelUtil<AdmMajor>(AdmMajor.class);
        util.exportExcel(response, list, "招生专业数据");
    }

    @PreAuthorize("@ss.hasPermi('admission:major:query')")
    @GetMapping(value = "/{majorId}")
    public AjaxResult getInfo(@PathVariable Long majorId)
    {
        return success(admMajorService.selectAdmMajorByMajorId(majorId));
    }

    @PreAuthorize("@ss.hasPermi('admission:major:add')")
    @Log(title = "招生专业管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody AdmMajor admMajor)
    {
        admMajor.setCreateBy(getUsername());
        return toAjax(admMajorService.insertAdmMajor(admMajor));
    }

    @PreAuthorize("@ss.hasPermi('admission:major:edit')")
    @Log(title = "招生专业管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody AdmMajor admMajor)
    {
        admMajor.setUpdateBy(getUsername());
        return toAjax(admMajorService.updateAdmMajor(admMajor));
    }

    @PreAuthorize("@ss.hasPermi('admission:major:remove')")
    @Log(title = "招生专业管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{majorIds}")
    public AjaxResult remove(@PathVariable Long[] majorIds)
    {
        return toAjax(admMajorService.deleteAdmMajorByMajorIds(majorIds));
    }
}
