package com.campusreuse.market.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.campusreuse.common.annotation.Excel;
import com.campusreuse.common.core.domain.BaseEntity;

/**
 * 敏感词对象 market_sensitive_word
 * 
 * @author campusreuse
 * @date 2026-01-10
 */
public class MarketSensitiveWord extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 敏感词ID */
    private Long wordId;

    /** 敏感词 */
    @Excel(name = "敏感词")
    private String word;

    /** 类型(common普通/porn涉黄/politics政治/abuse辱骂) */
    @Excel(name = "类型", readConverterExp = "common=普通,porn=涉黄,politics=政治,abuse=辱骂")
    private String wordType;

    /** 替换字符 */
    @Excel(name = "替换字符")
    private String replaceChar;

    /** 是否启用(0启用 1停用) */
    @Excel(name = "是否启用", readConverterExp = "0=启用,1=停用")
    private String isEnabled;

    public Long getWordId() {
        return wordId;
    }

    public void setWordId(Long wordId) {
        this.wordId = wordId;
    }

    public String getWord() {
        return word;
    }

    public void setWord(String word) {
        this.word = word;
    }

    public String getWordType() {
        return wordType;
    }

    public void setWordType(String wordType) {
        this.wordType = wordType;
    }

    public String getReplaceChar() {
        return replaceChar;
    }

    public void setReplaceChar(String replaceChar) {
        this.replaceChar = replaceChar;
    }

    public String getIsEnabled() {
        return isEnabled;
    }

    public void setIsEnabled(String isEnabled) {
        this.isEnabled = isEnabled;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("wordId", getWordId())
                .append("word", getWord())
                .append("wordType", getWordType())
                .append("replaceChar", getReplaceChar())
                .append("isEnabled", getIsEnabled())
                .append("createBy", getCreateBy())
                .append("createTime", getCreateTime())
                .append("updateBy", getUpdateBy())
                .append("updateTime", getUpdateTime())
                .append("remark", getRemark())
                .toString();
    }
}
