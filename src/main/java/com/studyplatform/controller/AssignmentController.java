package com.studyplatform.controller;

import com.studyplatform.dto.AssignmentDTO;
import com.studyplatform.entity.Assignment;
import com.studyplatform.service.AssignmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AssignmentController {

    private final AssignmentService assignmentService;

    @PostMapping("/lessons/{lessonId}/assignments")
    public ResponseEntity<AssignmentDTO> createAssignment(
            @PathVariable Long lessonId,
            @RequestBody Assignment assignment) {
        Assignment created = assignmentService.createAssignment(lessonId, assignment);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapToDTO(created));
    }

    @GetMapping("/assignments/{id}")
    public ResponseEntity<AssignmentDTO> getAssignmentById(@PathVariable Long id) {
        Assignment assignment = assignmentService.getAssignmentById(id);
        return ResponseEntity.ok(mapToDTO(assignment));
    }

    @GetMapping("/courses/{courseId}/assignments")
    public ResponseEntity<List<AssignmentDTO>> getAssignmentsByCourse(@PathVariable Long courseId) {
        List<AssignmentDTO> assignments = assignmentService.getAssignmentsByCourse(courseId).stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
        return ResponseEntity.ok(assignments);
    }

    @PutMapping("/assignments/{id}")
    public ResponseEntity<AssignmentDTO> updateAssignment(@PathVariable Long id, @RequestBody Assignment assignment) {
        Assignment updated = assignmentService.updateAssignment(id, assignment);
        return ResponseEntity.ok(mapToDTO(updated));
    }

    @DeleteMapping("/assignments/{id}")
    public ResponseEntity<Void> deleteAssignment(@PathVariable Long id) {
        assignmentService.deleteAssignment(id);
        return ResponseEntity.noContent().build();
    }

    private AssignmentDTO mapToDTO(Assignment assignment) {
        return AssignmentDTO.builder()
            .id(assignment.getId())
            .lessonId(assignment.getLesson() != null ? assignment.getLesson().getId() : null)
            .title(assignment.getTitle())
            .description(assignment.getDescription())
            .dueDate(assignment.getDueDate())
            .maxScore(assignment.getMaxScore())
            .build();
    }
}

