package com.law.education.controller;

import com.law.education.common.ApiResponse;
import com.law.education.common.PageResult;
import com.law.education.dto.request.ArticleQueryRequest;
import com.law.education.dto.request.ArticleSaveRequest;
import com.law.education.entity.Article;
import com.law.education.service.ArticleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/articles")
public class ArticleController {

    private final ArticleService articleService;

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN')")
    @PostMapping("/save")
    public ApiResponse<Article> save(@Valid @RequestBody ArticleSaveRequest request) {
        return ApiResponse.success(articleService.save(request));
    }

    @GetMapping("/page")
    public ApiResponse<PageResult<Article>> page(ArticleQueryRequest queryRequest) {
        return ApiResponse.success(articleService.page(queryRequest));
    }

    @GetMapping("/{id}")
    public ApiResponse<Article> getById(@PathVariable Long id,
                                        @RequestParam(defaultValue = "true") boolean increaseView) {
        return ApiResponse.success(articleService.getById(id, increaseView));
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN')")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        articleService.delete(id);
        return ApiResponse.success();
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/{id}/like")
    public ApiResponse<Article> like(@PathVariable Long id) {
        return ApiResponse.success(articleService.like(id));
    }
}
