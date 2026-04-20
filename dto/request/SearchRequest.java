package com.law.education.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SearchRequest {

    private Long userId;
    @NotBlank(message = "关键词不能为空")
    private String keyword;
    private Integer limit = 10;
}

