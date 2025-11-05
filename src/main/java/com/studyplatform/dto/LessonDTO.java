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
public class LessonDTO {
    private Long id;
    private Long moduleId;
    private String title;
    private String content;
    private String videoUrl;
    private Integer orderIndex;
    private List<AssignmentDTO> assignments;
}

