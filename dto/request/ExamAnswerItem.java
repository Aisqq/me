package com.law.education.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ExamAnswerItem {

    @NotNull(message = "题目ID不能为空")
    private Long questionId;
    private String answer;
}

