package com.campusreuse.system.service;

import java.util.List;
import com.campusreuse.system.domain.SysCreditLog;

/**
 * 校园信用分Service接口
 */
public interface ISysCreditService {
    /**
     * 更新用户信用分
     * 
     * @param userId      用户ID
     * @param type        变动类型
     * @param refId       关联ID
     * @param scoreChange 变动分数
     * @param reason      原因
     * @return 结果
     */
    public boolean changeCredit(Long userId, String type, Long refId, Integer scoreChange, String reason);

    /**
     * 查询信用分记录
     * 
     * @param sysCreditLog 查询条件
     * @return 记录列表
     */
    public List<SysCreditLog> selectSysCreditLogList(SysCreditLog sysCreditLog);
}
