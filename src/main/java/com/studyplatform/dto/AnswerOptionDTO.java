package com.studyplatform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnswerOptionDTO {
    private Long id;
    private Long questionId;
    private String text;
    private Boolean isCorrect;
    private Integer orderIndex;
}

