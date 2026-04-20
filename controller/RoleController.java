package com.law.education.controller;

import com.law.education.common.ApiResponse;
import com.law.education.dto.request.RoleAssignRequest;
import com.law.education.dto.request.RoleSaveRequest;
import com.law.education.entity.Role;
import com.law.education.service.RoleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/roles")
public class RoleController {

    private final RoleService roleService;

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN')")
    @GetMapping("/list")
    public ApiResponse<List<Role>> list() {
        return ApiResponse.success(roleService.list());
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN')")
    @PostMapping("/save")
    public ApiResponse<Role> save(@Valid @RequestBody RoleSaveRequest request) {
        return ApiResponse.success(roleService.save(request));
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN')")
    @PostMapping("/assign")
    public ApiResponse<Void> assign(@Valid @RequestBody RoleAssignRequest request) {
        roleService.assignRoles(request);
        return ApiResponse.success();
    }
}
