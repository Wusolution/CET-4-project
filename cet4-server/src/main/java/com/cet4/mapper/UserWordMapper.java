package com.cet4.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cet4.entity.UserWord;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface UserWordMapper extends BaseMapper<UserWord> {

    /** 指定词书中已学习(作答过)的单词数 */
    @Select("""
            SELECT COUNT(*) FROM user_word uw
            INNER JOIN word w ON w.id = uw.word_id
            WHERE uw.user_id = #{userId} AND w.book = #{book}
            """)
    long countStudiedInBook(@Param("userId") Long userId, @Param("book") String book);

    /** 今天学习(作答)过的单词数 */
    @Select("SELECT COUNT(*) FROM user_word WHERE user_id = #{userId} AND last_study_date = CURDATE()")
    long countToday(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM user_word WHERE user_id = #{userId} AND last_status = 0")
    long countDue(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM user_word WHERE user_id = #{userId} AND favorite = 1")
    long countFavorite(@Param("userId") Long userId);
}
