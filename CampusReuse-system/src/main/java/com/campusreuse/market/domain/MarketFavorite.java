package com.campusreuse.market.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.campusreuse.common.core.domain.BaseEntity;

/**
 * 收藏对象 market_favorite
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
public class MarketFavorite extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 收藏ID */
    private Long favoriteId;

    /** 用户ID */
    private Long userId;

    /** 商品ID */
    private Long goodsId;

    /** 删除标志（0代表存在 2代表删除） */
    private String delFlag;

    /** 商品标题 */
    private String goodsTitle;

    /** 商品图片 */
    private String images;

    /** 商品价格 */
    private java.math.BigDecimal price;

    /** 商品状态 */
    private String goodsStatus;

    public void setFavoriteId(Long favoriteId) {
        this.favoriteId = favoriteId;
    }

    public Long getFavoriteId() {
        return favoriteId;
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

    public void setDelFlag(String delFlag) {
        this.delFlag = delFlag;
    }

    public String getDelFlag() {
        return delFlag;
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
                .append("favoriteId", getFavoriteId())
                .append("userId", getUserId())
                .append("goodsId", getGoodsId())
                .append("delFlag", getDelFlag())
                .append("goodsTitle", getGoodsTitle())
                .append("images", getImages())
                .append("price", getPrice())
                .append("goodsStatus", getGoodsStatus())
                .append("createTime", getCreateTime())
                .toString();
    }
}
