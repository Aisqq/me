package com.law.education.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class
ArticleSaveRequest {

    private Long id;

    @NotNull(message = "分类不能为空")
    private Long categoryId;

    private Long authorId;

    @NotBlank(message = "标题不能为空")
    private String title;

    private String summary;

    @NotBlank(message = "内容不能为空")
    private String content;

    private Integer status;
}

