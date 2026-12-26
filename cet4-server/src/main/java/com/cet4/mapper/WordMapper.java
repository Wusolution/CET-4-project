package com.cet4.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cet4.entity.Word;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface WordMapper extends BaseMapper<Word> {

    /**
     * 随机抽取指定词书中用户还没学过的单词(用于每日新词)
     */
    @Select("""
            SELECT w.* FROM word w
            WHERE w.book = #{book}
              AND w.id NOT IN (SELECT uw.word_id FROM user_word uw WHERE uw.user_id = #{userId})
            ORDER BY RAND() LIMIT #{limit}
            """)
    List<Word> selectRandomUnlearned(@Param("userId") Long userId, @Param("limit") int limit, @Param("book") String book);

    /**
     * 待复习单词：最近一次答“不认识”的，按时间从旧到新
     */
    @Select("""
            SELECT w.* FROM word w
            INNER JOIN user_word uw ON uw.word_id = w.id
            WHERE uw.user_id = #{userId} AND uw.last_status = 0
            ORDER BY uw.last_study_date ASC, w.id ASC
            LIMIT #{limit}
            """)
    List<Word> selectDueReview(@Param("userId") Long userId, @Param("limit") int limit);

    /**
     * 用户收藏的单词
     */
    @Select("""
            SELECT w.* FROM word w
            INNER JOIN user_word uw ON uw.word_id = w.id
            WHERE uw.user_id = #{userId} AND uw.favorite = 1
            ORDER BY uw.updated_at DESC
            LIMIT #{limit}
            """)
    List<Word> selectFavorites(@Param("userId") Long userId, @Param("limit") int limit);
}
