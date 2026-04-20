package com.law.education.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class VideoSaveRequest {

    private Long id;
    @NotNull(message = "分类不能为空")
    private Long categoryId;
    private Long uploaderId;
    @NotBlank(message = "标题不能为空")
    private String title;
    private String description;
    private String coverUrl;
    @NotBlank(message = "视频地址不能为空")
    private String videoUrl;
    private Integer durationSec;
    private Integer status;
}

