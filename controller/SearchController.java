package com.law.education.controller;

import com.law.education.common.ApiResponse;
import com.law.education.dto.request.SearchRequest;
import com.law.education.entity.SearchLog;
import com.law.education.search.service.SearchIndexService;
import com.law.education.service.SearchService;
import com.law.education.vo.SearchResultVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/search")
public class SearchController {

    private final SearchService searchService;
    private final SearchIndexService searchIndexService;

    @GetMapping("/global")
    public ApiResponse<SearchResultVO> search(@Valid SearchRequest request) {
        return ApiResponse.success(searchService.search(request));
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN') or (#userId != null and @authz.isCurrentUser(#userId))")
    @GetMapping("/recent")
    public ApiResponse<List<SearchLog>> recent(@RequestParam(required = false) Long userId,
                                               @RequestParam(required = false) Integer limit) {
        return ApiResponse.success(searchService.recent(userId, limit));
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN')")
    @PostMapping("/index/rebuild")
    public ApiResponse<Void> rebuildIndex() {
        searchIndexService.rebuildAll();
        return ApiResponse.success();
    }
}
