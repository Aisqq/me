package com.law.education.controller;

import com.law.education.common.ApiResponse;
import com.law.education.common.PageResult;
import com.law.education.dto.BasePageQuery;
import com.law.education.dto.request.ExamGenerateRequest;
import com.law.education.dto.request.ExamSubmitRequest;
import com.law.education.entity.Exam;
import com.law.education.service.ExamService;
import com.law.education.vo.ExamDetailVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/exams")
public class ExamController {

    private final ExamService examService;

    @PreAuthorize("@authz.canUsePracticeForUser(#request.userId)")
    @PostMapping("/generate")
    public ApiResponse<ExamDetailVO> generate(@Valid @RequestBody ExamGenerateRequest request) {
        return ApiResponse.success(examService.generate(request));
    }

    @PreAuthorize("@authz.canAccessExam(#request.examId)")
    @PostMapping("/submit")
    public ApiResponse<ExamDetailVO> submit(@Valid @RequestBody ExamSubmitRequest request) {
        return ApiResponse.success(examService.submit(request));
    }

    @PreAuthorize("@authz.canAccessExam(#id)")
    @GetMapping("/{id}")
    public ApiResponse<ExamDetailVO> detail(@PathVariable Long id) {
        return ApiResponse.success(examService.detail(id));
    }

    @PreAuthorize("@authz.canUsePracticeForUser(#userId)")
    @GetMapping("/page")
    public ApiResponse<PageResult<Exam>> page(@RequestParam Long userId, BasePageQuery query) {
        return ApiResponse.success(examService.pageByUser(userId, query));
    }
}
