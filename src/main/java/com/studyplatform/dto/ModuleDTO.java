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
public class ModuleDTO {
    private Long id;
    private Long courseId;
    private String title;
    private Integer orderIndex;
    private String description;
    private List<LessonDTO> lessons;
}

