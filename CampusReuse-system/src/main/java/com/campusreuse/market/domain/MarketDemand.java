package com.campusreuse.market.domain;

import java.math.BigDecimal;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.campusreuse.common.annotation.Excel;
import com.campusreuse.common.core.domain.BaseEntity;

/**
 * 求购信息对象 market_demand
 * 
 * @author ruoyi
 * @date 2025-01-08
 */
public class MarketDemand extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 求购ID */
    private Long demandId;

    /** 用户ID */
    @Excel(name = "用户ID")
    private Long userId;

    /** 求购标题 */
    @Excel(name = "求购标题")
    private String title;

    /** 期望价格 */
    @Excel(name = "期望价格")
    private BigDecimal budget;

    /** 详细描述 */
    @Excel(name = "详细描述")
    private String description;

    /** 联系方式 */
    @Excel(name = "联系方式")
    private String contactWay;

    /** 状态（0发布中 1已完成 2已下架） */
    @Excel(name = "状态", readConverterExp = "0=发布中,1=已完成,2=已下架")
    private String status;

    /** 删除标志（0代表存在 2代表删除） */
    private String delFlag;

    /** 发布者昵称（非数据库字段） */
    private String nickName;

    /** 发布者头像（非数据库字段） */
    private String avatar;

    public void setDemandId(Long demandId) {
        this.demandId = demandId;
    }

    public Long getDemandId() {
        return demandId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    public void setBudget(BigDecimal budget) {
        this.budget = budget;
    }

    public BigDecimal getBudget() {
        return budget;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public void setContactWay(String contactWay) {
        this.contactWay = contactWay;
    }

    public String getContactWay() {
        return contactWay;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }

    public void setDelFlag(String delFlag) {
        this.delFlag = delFlag;
    }

    public String getDelFlag() {
        return delFlag;
    }

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("demandId", getDemandId())
                .append("userId", getUserId())
                .append("title", getTitle())
                .append("budget", getBudget())
                .append("description", getDescription())
                .append("contactWay", getContactWay())
                .append("status", getStatus())
                .append("delFlag", getDelFlag())
                .append("createBy", getCreateBy())
                .append("createTime", getCreateTime())
                .append("updateBy", getUpdateBy())
                .append("updateTime", getUpdateTime())
                .append("remark", getRemark())
                .toString();
    }
}
