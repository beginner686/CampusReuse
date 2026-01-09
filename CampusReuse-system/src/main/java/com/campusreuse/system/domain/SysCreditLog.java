package com.campusreuse.system.domain;

import com.campusreuse.common.annotation.Excel;
import com.campusreuse.common.core.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import java.util.Date;

/**
 * 信用分变动日志对象 sys_credit_log
 */
public class SysCreditLog extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 日志ID */
    private Long logId;

    /** 用户ID */
    @Excel(name = "用户ID")
    private Long userId;

    /** 变动类型 */
    @Excel(name = "变动类型")
    private String type;

    /** 变动分数 */
    @Excel(name = "变动分数")
    private Integer scoreChange;

    /** 变动原因 */
    @Excel(name = "变动原因")
    private String reason;

    /** 关联ID */
    @Excel(name = "关联ID")
    private Long refId;

    public void setLogId(Long logId) {
        this.logId = logId;
    }

    public Long getLogId() {
        return logId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }

    public void setScoreChange(Integer scoreChange) {
        this.scoreChange = scoreChange;
    }

    public Integer getScoreChange() {
        return scoreChange;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getReason() {
        return reason;
    }

    public void setRefId(Long refId) {
        this.refId = refId;
    }

    public Long getRefId() {
        return refId;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("logId", getLogId())
                .append("userId", getUserId())
                .append("type", getType())
                .append("scoreChange", getScoreChange())
                .append("reason", getReason())
                .append("refId", getRefId())
                .append("createTime", getCreateTime())
                .toString();
    }
}
