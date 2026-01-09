package com.campusreuse.system.mapper;

import java.util.List;
import com.campusreuse.system.domain.SysCreditLog;

/**
 * 信用分变动日志Mapper接口
 */
public interface SysCreditLogMapper {
    /**
     * 查询信用分变动日志
     * 
     * @param logId 信用分变动日志主键
     * @return 信用分变动日志
     */
    public SysCreditLog selectSysCreditLogByLogId(Long logId);

    /**
     * 查询信用分变动日志列表
     * 
     * @param sysCreditLog 信用分变动日志
     * @return 信用分变动日志集合
     */
    public List<SysCreditLog> selectSysCreditLogList(SysCreditLog sysCreditLog);

    /**
     * 新增信用分变动日志
     * 
     * @param sysCreditLog 信用分变动日志
     * @return 结果
     */
    public int insertSysCreditLog(SysCreditLog sysCreditLog);
}
