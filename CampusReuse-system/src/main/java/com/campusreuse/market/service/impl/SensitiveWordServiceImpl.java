package com.campusreuse.market.service.impl;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import javax.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.campusreuse.market.domain.MarketSensitiveWord;
import com.campusreuse.market.mapper.MarketSensitiveWordMapper;
import com.campusreuse.market.service.ISensitiveWordService;

/**
 * 敏感词检测服务实现
 * 使用 DFA(确定有限自动机) 算法实现高效敏感词匹配
 * 
 * @author campusreuse
 * @date 2026-01-10
 */
@Service
public class SensitiveWordServiceImpl implements ISensitiveWordService {

    private static final Logger log = LoggerFactory.getLogger(SensitiveWordServiceImpl.class);

    /** DFA 算法的敏感词树 */
    private Map<Character, Object> sensitiveWordMap = new ConcurrentHashMap<>();

    /** 敏感词列表缓存 */
    private List<String> wordList = new ArrayList<>();

    /** 是否结束标记 */
    private static final String IS_END = "isEnd";

    @Autowired
    private MarketSensitiveWordMapper sensitiveWordMapper;

    /**
     * 系统启动时初始化敏感词库
     */
    @PostConstruct
    public void init() {
        refreshCache();
    }

    /**
     * 刷新敏感词缓存，重新构建 DFA 树
     */
    @Override
    public void refreshCache() {
        log.info("开始刷新敏感词缓存...");
        try {
            List<MarketSensitiveWord> words = sensitiveWordMapper.selectAllEnabledWords();
            wordList = words.stream()
                    .map(MarketSensitiveWord::getWord)
                    .filter(w -> w != null && !w.trim().isEmpty())
                    .collect(Collectors.toList());

            // 重新构建 DFA 树
            sensitiveWordMap = new ConcurrentHashMap<>();
            for (String word : wordList) {
                addWord(word);
            }
            log.info("敏感词缓存刷新完成，共加载 {} 个敏感词", wordList.size());
        } catch (Exception e) {
            log.error("刷新敏感词缓存失败", e);
        }
    }

    /**
     * 向 DFA 树中添加敏感词
     */
    @SuppressWarnings("unchecked")
    private void addWord(String word) {
        if (word == null || word.trim().isEmpty()) {
            return;
        }
        word = word.trim().toLowerCase();
        Map<Character, Object> currentMap = sensitiveWordMap;

        for (int i = 0; i < word.length(); i++) {
            char c = word.charAt(i);
            Object obj = currentMap.get(c);

            if (obj == null) {
                Map<Character, Object> newMap = new HashMap<>();
                newMap.put(IS_END.charAt(0), false);
                currentMap.put(c, newMap);
                currentMap = newMap;
            } else {
                currentMap = (Map<Character, Object>) obj;
            }

            // 最后一个字符，标记为结束
            if (i == word.length() - 1) {
                currentMap.put(IS_END.charAt(0), true);
            }
        }
    }

    /**
     * 检测文本中的敏感词
     * 
     * @param text 待检测文本
     * @return 命中的敏感词集合
     */
    @Override
    public Set<String> check(String text) {
        Set<String> sensitiveWords = new LinkedHashSet<>();
        if (text == null || text.isEmpty() || sensitiveWordMap.isEmpty()) {
            return sensitiveWords;
        }

        text = text.toLowerCase();
        for (int i = 0; i < text.length(); i++) {
            int length = checkSensitiveWord(text, i);
            if (length > 0) {
                sensitiveWords.add(text.substring(i, i + length));
                i = i + length - 1; // 跳过已匹配的敏感词
            }
        }
        return sensitiveWords;
    }

    /**
     * 从指定位置开始检测敏感词
     * 
     * @param text       文本
     * @param beginIndex 开始位置
     * @return 敏感词长度，0表示未匹配
     */
    @SuppressWarnings("unchecked")
    private int checkSensitiveWord(String text, int beginIndex) {
        boolean flag = false;
        int matchLength = 0;
        Map<Character, Object> currentMap = sensitiveWordMap;

        for (int i = beginIndex; i < text.length(); i++) {
            char c = text.charAt(i);
            Object obj = currentMap.get(c);

            if (obj == null) {
                break;
            }

            currentMap = (Map<Character, Object>) obj;
            matchLength++;

            // 检查是否为敏感词结束
            Boolean isEnd = (Boolean) currentMap.get(IS_END.charAt(0));
            if (isEnd != null && isEnd) {
                flag = true;
                break;
            }
        }

        if (!flag) {
            matchLength = 0;
        }
        return matchLength;
    }

    /**
     * 检测文本是否包含敏感词
     */
    @Override
    public boolean contains(String text) {
        return !check(text).isEmpty();
    }

    /**
     * 替换文本中的敏感词
     */
    @Override
    public String replace(String text, String replaceChar) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        if (replaceChar == null) {
            replaceChar = "***";
        }

        Set<String> sensitiveWords = check(text);
        String result = text;
        for (String word : sensitiveWords) {
            // 生成等长度的替换字符
            String replacement = generateReplacement(replaceChar, word.length());
            result = result.replaceAll("(?i)" + word, replacement);
        }
        return result;
    }

    /**
     * 生成替换字符串
     */
    private String generateReplacement(String replaceChar, int length) {
        if (replaceChar.length() >= length) {
            return replaceChar.substring(0, length);
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(replaceChar.charAt(i % replaceChar.length()));
        }
        return sb.toString();
    }

    /**
     * 获取所有敏感词列表
     */
    @Override
    public List<String> getAllWords() {
        return new ArrayList<>(wordList);
    }
}
