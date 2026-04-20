package com.law.education.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class QuestionSaveRequest {

    private Long id;
    @NotNull(message = "分类不能为空")
    private Long categoryId;
    @NotNull(message = "类型不能为空")
    private Integer type;
    @NotNull(message = "难度不能为空")
    private Integer difficulty;
    @NotBlank(message = "题干不能为空")
    private String stem;
    private String optionsJson;
    @NotBlank(message = "答案不能为空")
    private String answer;
    private String analysis;
    private Integer score;
    private Integer status;
}

