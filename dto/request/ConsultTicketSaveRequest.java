package com.law.education.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ConsultTicketSaveRequest {

    private Long userId;
    @NotNull(message = "分类不能为空")
    private Long categoryId;
    @NotBlank(message = "问题内容不能为空")
    private String question;
}

