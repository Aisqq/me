package com.law.education.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class FavoriteSaveRequest {

    @NotNull(message = "用户ID不能为空")
    private Long userId;
    @NotNull(message = "收藏类型不能为空")
    private Integer targetType;
    @NotNull(message = "收藏目标不能为空")
    private Long targetId;
}

