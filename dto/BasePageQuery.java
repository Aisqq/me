package com.law.education.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class BasePageQuery {

    @Min(value = 1, message = "页码必须大于 0")
    private Long pageNum = 1L;

    @Min(value = 1, message = "每页条数必须大于 0")
    @Max(value = 100, message = "每页条数不能超过 100")
    private Long pageSize = 10L;

    public Long getOffset() {
        return (pageNum - 1) * pageSize;
    }
}

