package com.law.education.controller;

import com.law.education.common.ApiResponse;
import com.law.education.common.PageResult;
import com.law.education.dto.request.QuestionQueryRequest;
import com.law.education.dto.request.QuestionSaveRequest;
import com.law.education.entity.Question;
import com.law.education.service.QuestionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/questions")
public class QuestionController {

    private final QuestionService questionService;

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN')")
    @PostMapping("/save")
    public ApiResponse<Question> save(@Valid @RequestBody QuestionSaveRequest request) {
        return ApiResponse.success(questionService.save(request));
    }

    @PreAuthorize("@authz.canUsePracticeCenter()")
    @GetMapping("/page")
    public ApiResponse<PageResult<Question>> page(QuestionQueryRequest queryRequest) {
        return ApiResponse.success(questionService.page(queryRequest));
    }

    @PreAuthorize("@authz.canUsePracticeCenter()")
    @GetMapping("/{id}")
    public ApiResponse<Question> getById(@PathVariable Long id) {
        return ApiResponse.success(questionService.getById(id));
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN')")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        questionService.delete(id);
        return ApiResponse.success();
    }
}
