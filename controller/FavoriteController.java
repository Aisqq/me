package com.law.education.controller;

import com.law.education.common.ApiResponse;
import com.law.education.common.PageResult;
import com.law.education.dto.request.FavoriteQueryRequest;
import com.law.education.dto.request.FavoriteSaveRequest;
import com.law.education.service.FavoriteService;
import com.law.education.vo.FavoriteItemVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;

    @PreAuthorize("@authz.isCurrentUserOrAdmin(#request.userId)")
    @PostMapping("/add")
    public ApiResponse<Void> add(@Valid @RequestBody FavoriteSaveRequest request) {
        favoriteService.add(request);
        return ApiResponse.success();
    }

    @PreAuthorize("@authz.isCurrentUserOrAdmin(#request.userId)")
    @PostMapping("/remove")
    public ApiResponse<Void> remove(@Valid @RequestBody FavoriteSaveRequest request) {
        favoriteService.remove(request);
        return ApiResponse.success();
    }

    @PreAuthorize("@authz.isCurrentUserOrAdmin(#queryRequest.userId)")
    @GetMapping("/page")
    public ApiResponse<PageResult<FavoriteItemVO>> page(FavoriteQueryRequest queryRequest) {
        return ApiResponse.success(favoriteService.page(queryRequest));
    }
}
