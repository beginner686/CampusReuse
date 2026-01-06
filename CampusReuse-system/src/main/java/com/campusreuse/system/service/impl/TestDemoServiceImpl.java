package com.campusreuse.system.service.impl;

import java.util.List;
import com.campusreuse.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.campusreuse.system.mapper.TestDemoMapper;
import com.campusreuse.system.domain.TestDemo;
import com.campusreuse.system.service.ITestDemoService;

/**
 * 测试管理Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-07-17
 */
@Service
public class TestDemoServiceImpl implements ITestDemoService 
{
    @Autowired
    private TestDemoMapper testDemoMapper;

    /**
     * 查询测试管理
     * 
     * @param id 测试管理主键
     * @return 测试管理
     */
    @Override
    public TestDemo selectTestDemoById(Long id)
    {
        return testDemoMapper.selectTestDemoById(id);
    }

    /**
     * 查询测试管理列表
     * 
     * @param testDemo 测试管理
     * @return 测试管理
     */
    @Override
    public List<TestDemo> selectTestDemoList(TestDemo testDemo)
    {
        return testDemoMapper.selectTestDemoList(testDemo);
    }

    /**
     * 新增测试管理
     * 
     * @param testDemo 测试管理
     * @return 结果
     */
    @Override
    public int insertTestDemo(TestDemo testDemo)
    {
        testDemo.setCreateTime(DateUtils.getNowDate());
        return testDemoMapper.insertTestDemo(testDemo);
    }

    /**
     * 修改测试管理
     * 
     * @param testDemo 测试管理
     * @return 结果
     */
    @Override
    public int updateTestDemo(TestDemo testDemo)
    {
        testDemo.setUpdateTime(DateUtils.getNowDate());
        return testDemoMapper.updateTestDemo(testDemo);
    }

    /**
     * 批量删除测试管理
     * 
     * @param ids 需要删除的测试管理主键
     * @return 结果
     */
    @Override
    public int deleteTestDemoByIds(Long[] ids)
    {
        return testDemoMapper.deleteTestDemoByIds(ids);
    }

    /**
     * 删除测试管理信息
     * 
     * @param id 测试管理主键
     * @return 结果
     */
    @Override
    public int deleteTestDemoById(Long id)
    {
        return testDemoMapper.deleteTestDemoById(id);
    }
}
