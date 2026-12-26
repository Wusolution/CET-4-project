package com.cet4.controller;

import com.cet4.common.Result;
import com.cet4.common.UserContext;
import com.cet4.dto.AnswerRequest;
import com.cet4.dto.FavoriteRequest;
import com.cet4.dto.PlanVO;
import com.cet4.dto.StatsVO;
import com.cet4.dto.WordVO;
import com.cet4.service.StudyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/study")
@RequiredArgsConstructor
public class StudyController {

    private final StudyService studyService;

    /** 今日学习计划：待复习 + 新词（book 可选，默认 CET4） */
    @GetMapping("/plan")
    public Result<PlanVO> plan(@RequestParam(name = "book", required = false) String book) {
        return Result.ok(studyService.plan(UserContext.get(), book));
    }

    /** 提交作答：认识/不认识 */
    @PostMapping("/result")
    public Result<Void> answer(@Valid @RequestBody AnswerRequest req) {
        studyService.answer(UserContext.get(), req);
        return Result.ok();
    }

    /** 待复习单词 */
    @GetMapping("/review")
    public Result<List<WordVO>> review() {
        return Result.ok(studyService.reviewWords(UserContext.get()));
    }

    /** 收藏列表 */
    @GetMapping("/favorites")
    public Result<List<WordVO>> favorites() {
        return Result.ok(studyService.favorites(UserContext.get()));
    }

    /** 收藏/取消收藏 */
    @PostMapping("/favorite")
    public Result<Void> favorite(@Valid @RequestBody FavoriteRequest req) {
        studyService.setFavorite(UserContext.get(), req);
        return Result.ok();
    }

    /** 学习统计（book 可选，默认 CET4） */
    @GetMapping("/stats")
    public Result<StatsVO> stats(@RequestParam(name = "book", required = false) String book) {
        return Result.ok(studyService.stats(UserContext.get(), book));
    }
}
