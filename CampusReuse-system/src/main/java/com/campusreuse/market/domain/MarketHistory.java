package com.campusreuse.market.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.campusreuse.common.core.domain.BaseEntity;

/**
 * 浏览记录对象 market_history
 * 
 * @author ruoyi
 * @date 2025-01-07
 */
public class MarketHistory extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 历史ID */
    private Long historyId;

    /** 用户ID */
    private Long userId;

    /** 商品ID */
    private Long goodsId;

    /** 浏览时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date viewTime;

    /** 商品标题 */
    private String goodsTitle;

    /** 商品图片 */
    private String images;

    /** 商品价格 */
    private java.math.BigDecimal price;

    /** 商品状态 */
    private String goodsStatus;

    public void setHistoryId(Long historyId) {
        this.historyId = historyId;
    }

    public Long getHistoryId() {
        return historyId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setGoodsId(Long goodsId) {
        this.goodsId = goodsId;
    }

    public Long getGoodsId() {
        return goodsId;
    }

    public void setViewTime(Date viewTime) {
        this.viewTime = viewTime;
    }

    public Date getViewTime() {
        return viewTime;
    }

    public void setGoodsTitle(String goodsTitle) {
        this.goodsTitle = goodsTitle;
    }

    public String getGoodsTitle() {
        return goodsTitle;
    }

    public void setImages(String images) {
        this.images = images;
    }

    public String getImages() {
        return images;
    }

    public void setPrice(java.math.BigDecimal price) {
        this.price = price;
    }

    public java.math.BigDecimal getPrice() {
        return price;
    }

    public void setGoodsStatus(String goodsStatus) {
        this.goodsStatus = goodsStatus;
    }

    public String getGoodsStatus() {
        return goodsStatus;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("historyId", getHistoryId())
                .append("userId", getUserId())
                .append("goodsId", getGoodsId())
                .append("viewTime", getViewTime())
                .append("goodsTitle", getGoodsTitle())
                .append("images", getImages())
                .append("price", getPrice())
                .append("goodsStatus", getGoodsStatus())
                .toString();
    }
}
