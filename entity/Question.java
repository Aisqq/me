package com.law.education.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Question {

    private Long id;
    private Long categoryId;
    private Byte type;
    private Byte difficulty;
    private String stem;
    private String optionsJson;
    private String answer;
    private String analysis;
    private Integer score;
    private Byte status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
