package com.campusreuse.system.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.campusreuse.common.annotation.Log;
import com.campusreuse.common.core.controller.BaseController;
import com.campusreuse.common.core.domain.AjaxResult;
import com.campusreuse.common.enums.BusinessType;
import com.campusreuse.system.domain.TestDemo;
import com.campusreuse.system.service.ITestDemoService;
import com.campusreuse.common.utils.poi.ExcelUtil;
import com.campusreuse.common.core.page.TableDataInfo;

/**
 * 测试管理Controller
 * 
 * @author ruoyi
 * @date 2025-07-17
 */
@RestController
@RequestMapping({"/system/demo", "/test/demo"})
public class TestDemoController extends BaseController
{
    @Autowired
    private ITestDemoService testDemoService;

    /**
     * 查询测试管理列表
     */
    @PreAuthorize("@ss.hasPermi('system:demo:list')")
    @GetMapping("/list")
    public TableDataInfo list(TestDemo testDemo)
    {
        startPage();
        List<TestDemo> list = testDemoService.selectTestDemoList(testDemo);
        return getDataTable(list);
    }

    /**
     * 导出测试管理列表
     */
    @PreAuthorize("@ss.hasPermi('system:demo:export')")
    @Log(title = "测试管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, TestDemo testDemo)
    {
        List<TestDemo> list = testDemoService.selectTestDemoList(testDemo);
        ExcelUtil<TestDemo> util = new ExcelUtil<TestDemo>(TestDemo.class);
        util.exportExcel(response, list, "测试管理数据");
    }

    /**
     * 获取测试管理详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:demo:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(testDemoService.selectTestDemoById(id));
    }

    /**
     * 新增测试管理
     */
    @PreAuthorize("@ss.hasPermi('system:demo:add')")
    @Log(title = "测试管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody TestDemo testDemo)
    {
        return toAjax(testDemoService.insertTestDemo(testDemo));
    }

    /**
     * 修改测试管理
     */
    @PreAuthorize("@ss.hasPermi('system:demo:edit')")
    @Log(title = "测试管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody TestDemo testDemo)
    {
        return toAjax(testDemoService.updateTestDemo(testDemo));
    }

    /**
     * 删除测试管理
     */
    @PreAuthorize("@ss.hasPermi('system:demo:remove')")
    @Log(title = "测试管理", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(testDemoService.deleteTestDemoByIds(ids));
    }
}
