package com.law.education.controller;

import com.law.education.common.ApiResponse;
import com.law.education.common.PageResult;
import com.law.education.dto.request.UserProfileUpdateRequest;
import com.law.education.dto.request.UserQueryRequest;
import com.law.education.dto.request.UserStatusUpdateRequest;
import com.law.education.service.UserService;
import com.law.education.vo.UserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    @PreAuthorize("@authz.isCurrentUserOrAdmin(#id)")
    @GetMapping("/{id}")
    public ApiResponse<UserVO> getById(@PathVariable Long id) {
        return ApiResponse.success(userService.getById(id));
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN')")
    @GetMapping("/page")
    public ApiResponse<PageResult<UserVO>> page(UserQueryRequest queryRequest) {
        return ApiResponse.success(userService.page(queryRequest));
    }

    @PreAuthorize("@authz.isCurrentUserOrAdmin(#request.id)")
    @PutMapping("/profile")
    public ApiResponse<UserVO> updateProfile(@Valid @RequestBody UserProfileUpdateRequest request) {
        return ApiResponse.success(userService.updateProfile(request));
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN') and @authz.canManageUserStatus(#request.id)")
    @PutMapping("/status")
    public ApiResponse<Void> updateStatus(@Valid @RequestBody UserStatusUpdateRequest request) {
        userService.updateStatus(request);
        return ApiResponse.success();
    }
}
