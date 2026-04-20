package com.law.education.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Video {

    private Long id;
    private Long categoryId;
    private Long uploaderId;
    private String title;
    private String description;
    private String coverUrl;
    private String videoUrl;
    private Integer durationSec;
    private Byte status;
    private Long playCount;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
}
