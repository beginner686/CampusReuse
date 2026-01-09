package com.campusreuse.system.service.impl;

import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.campusreuse.common.core.domain.entity.SysUser;
import com.campusreuse.system.domain.SysCreditLog;
import com.campusreuse.system.mapper.SysCreditLogMapper;
import com.campusreuse.system.mapper.SysUserMapper;
import com.campusreuse.system.service.ISysCreditService;

/**
 * 校园信用分Service业务层处理
 */
@Service
public class SysCreditServiceImpl implements ISysCreditService {
    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private SysCreditLogMapper creditLogMapper;

    /**
     * 更新用户信用分
     */
    @Override
    @Transactional
    public boolean changeCredit(Long userId, String type, Long refId, Integer scoreChange, String reason) {
        SysUser user = userMapper.selectUserById(userId);
        if (user == null)
            return false;

        // 1. 计算新分数
        int currentScore = user.getCreditScore() == null ? 80 : user.getCreditScore();
        int newScore = currentScore + scoreChange;

        // 信用分最低0分，最高950分(参考)
        if (newScore < 0)
            newScore = 0;
        if (newScore > 950)
            newScore = 950;

        user.setCreditScore(newScore);
        userMapper.updateUser(user);

        // 2. 插入日志
        SysCreditLog log = new SysCreditLog();
        log.setUserId(userId);
        log.setType(type);
        log.setRefId(refId);
        log.setScoreChange(scoreChange);
        log.setReason(reason);
        log.setCreateTime(new Date());
        creditLogMapper.insertSysCreditLog(log);

        return true;
    }

    /**
     * 查询信用分记录
     */
    @Override
    public List<SysCreditLog> selectSysCreditLogList(SysCreditLog sysCreditLog) {
        return creditLogMapper.selectSysCreditLogList(sysCreditLog);
    }
}
