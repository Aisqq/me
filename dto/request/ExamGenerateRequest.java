package com.law.education.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ExamGenerateRequest {

    @NotNull(message = "用户ID不能为空")
    private Long userId;
    private Long categoryId;
    private Integer questionCount;
}

