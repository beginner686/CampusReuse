package com.campusreuse.market.service;

import java.util.List;
import java.util.Set;

/**
 * 敏感词检测服务接口
 * 
 * @author campusreuse
 * @date 2026-01-10
 */
public interface ISensitiveWordService {

    /**
     * 检测文本中的敏感词
     * 
     * @param text 待检测文本
     * @return 命中的敏感词集合
     */
    Set<String> check(String text);

    /**
     * 检测文本是否包含敏感词
     * 
     * @param text 待检测文本
     * @return true=包含敏感词
     */
    boolean contains(String text);

    /**
     * 替换文本中的敏感词
     * 
     * @param text        待处理文本
     * @param replaceChar 替换字符
     * @return 处理后的文本
     */
    String replace(String text, String replaceChar);

    /**
     * 刷新敏感词缓存
     */
    void refreshCache();

    /**
     * 获取所有敏感词列表
     * 
     * @return 敏感词列表
     */
    List<String> getAllWords();
}
