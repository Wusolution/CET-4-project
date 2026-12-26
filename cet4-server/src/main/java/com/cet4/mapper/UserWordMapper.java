package com.cet4.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cet4.entity.UserWord;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface UserWordMapper extends BaseMapper<UserWord> {

    @Select("SELECT COUNT(*) FROM user_word WHERE user_id = #{userId}")
    long countStudied(@Param("userId") Long userId);

    /** 今天学习(作答)过的单词数 */
    @Select("SELECT COUNT(*) FROM user_word WHERE user_id = #{userId} AND last_study_date = CURDATE()")
    long countToday(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM user_word WHERE user_id = #{userId} AND last_status = 0")
    long countDue(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM user_word WHERE user_id = #{userId} AND favorite = 1")
    long countFavorite(@Param("userId") Long userId);
}
