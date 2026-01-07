package com.campusreuse.market.domain.dto;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商品浏览查询参数DTO
 * 
 * @author ruoyi
 * @date 2025-01-07
 */
public class GoodsMallQuery implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 商品标题（模糊查询） */
    private String goodsTitle;

    /** 分类ID */
    private Long categoryId;

    /** 最低价格 */
    private BigDecimal minPrice;

    /** 最高价格 */
    private BigDecimal maxPrice;

    /** 排序字段 */
    private String orderByColumn;

    /** 排序方式 asc/desc */
    private String isAsc;

    // Getters and Setters
    public String getGoodsTitle() {
        return goodsTitle;
    }

    public void setGoodsTitle(String goodsTitle) {
        this.goodsTitle = goodsTitle;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public BigDecimal getMinPrice() {
        return minPrice;
    }

    public void setMinPrice(BigDecimal minPrice) {
        this.minPrice = minPrice;
    }

    public BigDecimal getMaxPrice() {
        return maxPrice;
    }

    public void setMaxPrice(BigDecimal maxPrice) {
        this.maxPrice = maxPrice;
    }

    public String getOrderByColumn() {
        return orderByColumn;
    }

    public void setOrderByColumn(String orderByColumn) {
        this.orderByColumn = orderByColumn;
    }

    public String getIsAsc() {
        return isAsc;
    }

    public void setIsAsc(String isAsc) {
        this.isAsc = isAsc;
    }
}
