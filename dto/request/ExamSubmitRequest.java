package com.law.education.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class ExamSubmitRequest {

    @NotNull(message = "考试ID不能为空")
    private Long examId;

    @Valid
    @NotEmpty(message = "答题内容不能为空")
    private List<ExamAnswerItem> answers;
}

