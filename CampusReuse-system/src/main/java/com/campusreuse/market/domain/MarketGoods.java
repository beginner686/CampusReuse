package com.campusreuse.market.domain;

import java.math.BigDecimal;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.campusreuse.common.annotation.Excel;
import com.campusreuse.common.core.domain.BaseEntity;

/**
 * 商品对象 market_goods
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
public class MarketGoods extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 商品ID */
    private Long goodsId;

    /** 商品标题 */
    @Excel(name = "商品标题")
    private String goodsTitle;

    /** 商品描述 */
    @Excel(name = "商品描述")
    private String goodsDesc;

    /** 分类ID */
    @Excel(name = "分类ID")
    private Long categoryId;

    /** 商品价格 */
    @Excel(name = "商品价格")
    private BigDecimal price;

    /** 原价 */
    @Excel(name = "原价")
    private BigDecimal originalPrice;

    /** 商品图片(多张,逗号分隔) */
    private String images;

    /** 卖家ID */
    @Excel(name = "卖家ID")
    private Long sellerId;

    /** 商品状态（0在售 1已售 2下架） */
    @Excel(name = "商品状态", readConverterExp = "0=在售,1=已售,2=下架")
    private String goodsStatus;

    /** 浏览次数 */
    @Excel(name = "浏览次数")
    private Integer viewCount;

    /** 收藏次数 */
    @Excel(name = "收藏次数")
    private Integer favoriteCount;

    /** 联系方式 */
    @Excel(name = "联系方式")
    private String contactWay;

    /** 交易地点 */
    @Excel(name = "交易地点")
    private String location;

    /** 是否新品（0否 1是） */
    @Excel(name = "是否新品", readConverterExp = "0=否,1=是")
    private String isNew;

    /** 删除标志（0代表存在 2代表删除） */
    private String delFlag;

    /** 审核状态（0待审核 1已通过 2已拒绝） */
    @Excel(name = "审核状态", readConverterExp = "0=待审核,1=已通过,2=已拒绝")
    private String auditStatus;

    /** 审核备注 */
    private String auditRemark;

    /** 卖家昵称（查询字段） */
    private String sellerNickName;

    /** 卖家头像（查询字段） */
    private String sellerAvatar;

    /** 分类名称（查询字段） */
    private String categoryName;

    public void setGoodsId(Long goodsId) {
        this.goodsId = goodsId;
    }

    public Long getGoodsId() {
        return goodsId;
    }

    public void setGoodsTitle(String goodsTitle) {
        this.goodsTitle = goodsTitle;
    }

    public String getGoodsTitle() {
        return goodsTitle;
    }

    public void setGoodsDesc(String goodsDesc) {
        this.goodsDesc = goodsDesc;
    }

    public String getGoodsDesc() {
        return goodsDesc;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setOriginalPrice(BigDecimal originalPrice) {
        this.originalPrice = originalPrice;
    }

    public BigDecimal getOriginalPrice() {
        return originalPrice;
    }

    public void setImages(String images) {
        this.images = images;
    }

    public String getImages() {
        return images;
    }

    public void setSellerId(Long sellerId) {
        this.sellerId = sellerId;
    }

    public Long getSellerId() {
        return sellerId;
    }

    public void setGoodsStatus(String goodsStatus) {
        this.goodsStatus = goodsStatus;
    }

    public String getGoodsStatus() {
        return goodsStatus;
    }

    public void setViewCount(Integer viewCount) {
        this.viewCount = viewCount;
    }

    public Integer getViewCount() {
        return viewCount;
    }

    public void setFavoriteCount(Integer favoriteCount) {
        this.favoriteCount = favoriteCount;
    }

    public Integer getFavoriteCount() {
        return favoriteCount;
    }

    public void setContactWay(String contactWay) {
        this.contactWay = contactWay;
    }

    public String getContactWay() {
        return contactWay;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getLocation() {
        return location;
    }

    public void setIsNew(String isNew) {
        this.isNew = isNew;
    }

    public String getIsNew() {
        return isNew;
    }

    public void setDelFlag(String delFlag) {
        this.delFlag = delFlag;
    }

    public String getDelFlag() {
        return delFlag;
    }

    public void setAuditStatus(String auditStatus) {
        this.auditStatus = auditStatus;
    }

    public String getAuditStatus() {
        return auditStatus;
    }

    public void setAuditRemark(String auditRemark) {
        this.auditRemark = auditRemark;
    }

    public String getAuditRemark() {
        return auditRemark;
    }

    public String getSellerNickName() {
        return sellerNickName;
    }

    public void setSellerNickName(String sellerNickName) {
        this.sellerNickName = sellerNickName;
    }

    public void setSellerAvatar(String sellerAvatar) {
        this.sellerAvatar = sellerAvatar;
    }

    public String getSellerAvatar() {
        return sellerAvatar;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("goodsId", getGoodsId())
                .append("goodsTitle", getGoodsTitle())
                .append("goodsDesc", getGoodsDesc())
                .append("categoryId", getCategoryId())
                .append("price", getPrice())
                .append("originalPrice", getOriginalPrice())
                .append("images", getImages())
                .append("sellerId", getSellerId())
                .append("goodsStatus", getGoodsStatus())
                .append("viewCount", getViewCount())
                .append("favoriteCount", getFavoriteCount())
                .append("contactWay", getContactWay())
                .append("location", getLocation())
                .append("isNew", getIsNew())
                .append("delFlag", getDelFlag())
                .append("auditStatus", getAuditStatus())
                .append("auditRemark", getAuditRemark())
                .append("createBy", getCreateBy())
                .append("createTime", getCreateTime())
                .append("updateBy", getUpdateBy())
                .append("updateTime", getUpdateTime())
                .append("remark", getRemark())
                .toString();
    }
}
