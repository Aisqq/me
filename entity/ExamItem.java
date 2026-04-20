package com.law.education.entity;

import lombok.Data;

@Data
public class ExamItem {

    private Long id;
    private Long examId;
    private Long questionId;
    private Integer qScore;
    private String userAnswer;
    private Byte correct;
}
