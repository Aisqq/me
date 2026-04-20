package com.law.education.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class VideoProgressRequest {

    @NotNull(message = "用户ID不能为空")
    private Long userId;
    @NotNull(message = "视频ID不能为空")
    private Long videoId;
    @NotNull(message = "播放进度不能为空")
    private Integer progressSec;
}

