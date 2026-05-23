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
import com.ruoyi.admission.domain.AdmSchool;
import com.ruoyi.admission.service.IAdmSchoolService;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;

/**
 * 招生学校管理
 */
@RestController
@RequestMapping("/admission/school")
public class AdmSchoolController extends BaseController
{
    @Autowired
    private IAdmSchoolService admSchoolService;

    @PreAuthorize("@ss.hasPermi('admission:school:list')")
    @GetMapping("/list")
    public TableDataInfo list(AdmSchool admSchool)
    {
        startPage();
        List<AdmSchool> list = admSchoolService.selectAdmSchoolList(admSchool);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('admission:school:export')")
    @Log(title = "招生学校管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, AdmSchool admSchool)
    {
        List<AdmSchool> list = admSchoolService.selectAdmSchoolList(admSchool);
        ExcelUtil<AdmSchool> util = new ExcelUtil<AdmSchool>(AdmSchool.class);
        util.exportExcel(response, list, "招生学校数据");
    }

    @PreAuthorize("@ss.hasPermi('admission:school:query')")
    @GetMapping(value = "/{schoolId}")
    public AjaxResult getInfo(@PathVariable Long schoolId)
    {
        return success(admSchoolService.selectAdmSchoolBySchoolId(schoolId));
    }

    @PreAuthorize("@ss.hasPermi('admission:school:add')")
    @Log(title = "招生学校管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody AdmSchool admSchool)
    {
        admSchool.setCreateBy(getUsername());
        return toAjax(admSchoolService.insertAdmSchool(admSchool));
    }

    @PreAuthorize("@ss.hasPermi('admission:school:edit')")
    @Log(title = "招生学校管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody AdmSchool admSchool)
    {
        admSchool.setUpdateBy(getUsername());
        return toAjax(admSchoolService.updateAdmSchool(admSchool));
    }

    @PreAuthorize("@ss.hasPermi('admission:school:remove')")
    @Log(title = "招生学校管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{schoolIds}")
    public AjaxResult remove(@PathVariable Long[] schoolIds)
    {
        return toAjax(admSchoolService.deleteAdmSchoolBySchoolIds(schoolIds));
    }
}
