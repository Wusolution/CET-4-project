package com.cet4.controller;

import com.cet4.common.Result;
import com.cet4.common.UserContext;
import com.cet4.dto.DailyTargetRequest;
import com.cet4.service.StudyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final StudyService studyService;

    /** 修改每日新词数量 */
    @PutMapping("/daily-target")
    public Result<Void> updateDailyTarget(@Valid @RequestBody DailyTargetRequest req) {
        studyService.updateDailyTarget(UserContext.get(), req.target());
        return Result.ok();
    }
}
