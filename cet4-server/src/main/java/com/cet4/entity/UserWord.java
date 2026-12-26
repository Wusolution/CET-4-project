package com.cet4.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("user_word")
public class UserWord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long wordId;

    /** 最近一次作答：1 认识，0 不认识 */
    private Integer lastStatus;

    /** 是否收藏：1 是，0 否 */
    private Integer favorite;

    /** 累计学习次数 */
    private Integer studyCount;

    private LocalDate firstStudyDate;

    private LocalDate lastStudyDate;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
