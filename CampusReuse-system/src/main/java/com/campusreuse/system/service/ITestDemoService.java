package com.campusreuse.system.service;

import java.util.List;
import com.campusreuse.system.domain.TestDemo;

/**
 * 测试管理Service接口
 * 
 * @author ruoyi
 * @date 2025-07-17
 */
public interface ITestDemoService 
{
    /**
     * 查询测试管理
     * 
     * @param id 测试管理主键
     * @return 测试管理
     */
    public TestDemo selectTestDemoById(Long id);

    /**
     * 查询测试管理列表
     * 
     * @param testDemo 测试管理
     * @return 测试管理集合
     */
    public List<TestDemo> selectTestDemoList(TestDemo testDemo);

    /**
     * 新增测试管理
     * 
     * @param testDemo 测试管理
     * @return 结果
     */
    public int insertTestDemo(TestDemo testDemo);

    /**
     * 修改测试管理
     * 
     * @param testDemo 测试管理
     * @return 结果
     */
    public int updateTestDemo(TestDemo testDemo);

    /**
     * 批量删除测试管理
     * 
     * @param ids 需要删除的测试管理主键集合
     * @return 结果
     */
    public int deleteTestDemoByIds(Long[] ids);

    /**
     * 删除测试管理信息
     * 
     * @param id 测试管理主键
     * @return 结果
     */
    public int deleteTestDemoById(Long id);
}
