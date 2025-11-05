package com.studyplatform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuestionDTO {
    private Long id;
    private Long quizId;
    private String text;
    private String type;
    private Integer orderIndex;
    private List<AnswerOptionDTO> answerOptions;
}

