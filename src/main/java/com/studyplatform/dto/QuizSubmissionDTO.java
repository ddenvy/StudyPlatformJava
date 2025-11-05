package com.studyplatform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuizSubmissionDTO {
    private Long id;
    private Long quizId;
    private Long studentId;
    private String studentName;
    private Integer score;
    private Double percentage;
    private LocalDateTime takenAt;
}

