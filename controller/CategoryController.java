package com.law.education.controller;

import com.law.education.common.ApiResponse;
import com.law.education.common.PageResult;
import com.law.education.dto.request.CategoryQueryRequest;
import com.law.education.dto.request.CategorySaveRequest;
import com.law.education.entity.Category;
import com.law.education.service.CategoryService;
import com.law.education.vo.CategoryTreeVO;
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

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN')")
    @PostMapping("/save")
    public ApiResponse<Category> save(@Valid @RequestBody CategorySaveRequest request) {
        return ApiResponse.success(categoryService.save(request));
    }

    @GetMapping("/page")
    public ApiResponse<PageResult<Category>> page(CategoryQueryRequest queryRequest) {
        return ApiResponse.success(categoryService.page(queryRequest));
    }

    @GetMapping("/tree")
    public ApiResponse<List<CategoryTreeVO>> tree(@RequestParam Integer type,
                                                  @RequestParam(required = false) Integer enabled) {
        return ApiResponse.success(categoryService.tree(type, enabled));
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN')")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return ApiResponse.success();
    }
}
