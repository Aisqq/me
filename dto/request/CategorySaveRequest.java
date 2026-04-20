package com.law.education.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CategorySaveRequest {

    private Long id;
    private Long parentId;
    @NotNull(message = "类型不能为空")
    private Integer type;
    @NotBlank(message = "名称不能为空")
    private String name;
    private Integer sortNo;
    private Integer enabled;
}

