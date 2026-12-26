package com.cet4.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.cet4.common.BizException;
import com.cet4.dto.AnswerRequest;
import com.cet4.dto.FavoriteRequest;
import com.cet4.dto.PlanVO;
import com.cet4.dto.StatsVO;
import com.cet4.dto.WordVO;
import com.cet4.entity.User;
import com.cet4.entity.UserWord;
import com.cet4.entity.Word;
import com.cet4.mapper.UserMapper;
import com.cet4.mapper.UserWordMapper;
import com.cet4.mapper.WordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * 学习核心服务：每日计划 / 作答记录 / 复习 / 收藏 / 统计
 */
@Service
@RequiredArgsConstructor
public class StudyService {

    private static final int REVIEW_LIMIT = 30;
    private static final int DEFAULT_TARGET = 15;
    public static final String DEFAULT_BOOK = "CET4";

    private final UserMapper userMapper;
    private final WordMapper wordMapper;
    private final UserWordMapper userWordMapper;

    /** 今日学习计划：待复习词在前，新词在后（按词书取新词） */
    public PlanVO plan(Long userId, String book) {
        List<Word> dueWords = wordMapper.selectDueReview(userId, REVIEW_LIMIT);
        List<Word> newWords = wordMapper.selectRandomUnlearned(userId, dailyTargetOf(userId), normalizeBook(book));

        List<WordVO> reviews = dueWords.stream().map(WordVO::from).toList();
        List<WordVO> news = newWords.stream().map(WordVO::from).toList();
        return new PlanVO(reviews, news);
    }

    /** 提交作答结果：认识 / 不认识 */
    @Transactional
    public void answer(Long userId, AnswerRequest req) {
        Word word = wordMapper.selectById(req.wordId());
        if (word == null) {
            throw new BizException("单词不存在");
        }
        LocalDate today = LocalDate.now();
        int status = Boolean.TRUE.equals(req.recognized()) ? 1 : 0;

        UserWord uw = userWordMapper.selectOne(new LambdaQueryWrapper<UserWord>()
                .eq(UserWord::getUserId, userId)
                .eq(UserWord::getWordId, req.wordId()));

        if (uw == null) {
            uw = new UserWord();
            uw.setUserId(userId);
            uw.setWordId(req.wordId());
            uw.setLastStatus(status);
            uw.setFavorite(0);
            uw.setStudyCount(1);
            uw.setFirstStudyDate(today);
            uw.setLastStudyDate(today);
            userWordMapper.insert(uw);
        } else {
            uw.setLastStatus(status);
            uw.setStudyCount(uw.getStudyCount() == null ? 1 : uw.getStudyCount() + 1);
            uw.setLastStudyDate(today);
            userWordMapper.updateById(uw);
        }
    }

    /** 待复习单词列表(答“不认识”的) */
    public List<WordVO> reviewWords(Long userId) {
        return wordMapper.selectDueReview(userId, 100).stream().map(WordVO::from).toList();
    }

    /** 收藏列表 */
    public List<WordVO> favorites(Long userId) {
        return wordMapper.selectFavorites(userId, 500).stream().map(WordVO::from).toList();
    }

    /** 收藏 / 取消收藏 */
    @Transactional
    public void setFavorite(Long userId, FavoriteRequest req) {
        if (wordMapper.selectById(req.wordId()) == null) {
            throw new BizException("单词不存在");
        }
        UserWord uw = userWordMapper.selectOne(new LambdaQueryWrapper<UserWord>()
                .eq(UserWord::getUserId, userId)
                .eq(UserWord::getWordId, req.wordId()));

        int fav = Boolean.TRUE.equals(req.favorite()) ? 1 : 0;
        if (uw == null) {
            if (fav == 0) {
                return;
            }
            uw = new UserWord();
            uw.setUserId(userId);
            uw.setWordId(req.wordId());
            uw.setFavorite(1);
            uw.setLastStatus(null);
            uw.setStudyCount(0);
            userWordMapper.insert(uw);
        } else {
            uw.setFavorite(fav);
            userWordMapper.updateById(uw);
        }
    }

    public StatsVO stats(Long userId, String book) {
        String normalized = normalizeBook(book);
        long total = wordMapper.selectCount(new LambdaQueryWrapper<Word>().eq(Word::getBook, normalized));
        long studied = userWordMapper.countStudiedInBook(userId, normalized);
        long today = userWordMapper.countToday(userId);
        long due = userWordMapper.countDue(userId);
        long fav = userWordMapper.countFavorite(userId);
        int progress = total == 0 ? 0 : (int) Math.round(studied * 100.0 / total);
        return new StatsVO(total, studied, today, due, fav, progress, dailyTargetOf(userId));
    }

    private String normalizeBook(String book) {
        if (book == null || book.isBlank()) {
            return DEFAULT_BOOK;
        }
        String upper = book.trim().toUpperCase();
        return switch (upper) {
            case "CET4", "CET6" -> upper;
            default -> throw new BizException("不支持的词书: " + book);
        };
    }

    public void updateDailyTarget(Long userId, Integer target) {
        userMapper.update(null, new LambdaUpdateWrapper<User>()
                .eq(User::getId, userId)
                .set(User::getDailyTarget, target));
    }

    private int dailyTargetOf(Long userId) {
        User user = userMapper.selectById(userId);
        return user != null && user.getDailyTarget() != null
                ? user.getDailyTarget()
                : DEFAULT_TARGET;
    }
}
