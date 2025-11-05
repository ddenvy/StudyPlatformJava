package com.studyplatform.controller;

import com.studyplatform.dto.GradeSubmissionDTO;
import com.studyplatform.dto.SubmissionDTO;
import com.studyplatform.service.SubmissionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SubmissionController {

    private final SubmissionService submissionService;

    @PostMapping("/assignments/{assignmentId}/submit")
    public ResponseEntity<SubmissionDTO> submitAssignment(
            @PathVariable Long assignmentId,
            @RequestParam Long studentId,
            @RequestBody String content) {
        var submission = submissionService.submitAssignment(assignmentId, studentId, content);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapToDTO(submission));
    }

    @GetMapping("/assignments/{assignmentId}/submissions")
    public ResponseEntity<List<SubmissionDTO>> getSubmissionsByAssignment(@PathVariable Long assignmentId) {
        List<SubmissionDTO> submissions = submissionService.getSubmissionsByAssignment(assignmentId).stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
        return ResponseEntity.ok(submissions);
    }

    @GetMapping("/users/{userId}/submissions")
    public ResponseEntity<List<SubmissionDTO>> getSubmissionsByStudent(@PathVariable Long userId) {
        List<SubmissionDTO> submissions = submissionService.getSubmissionsByStudent(userId).stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
        return ResponseEntity.ok(submissions);
    }

    @PutMapping("/submissions/{id}/grade")
    public ResponseEntity<SubmissionDTO> gradeSubmission(
            @PathVariable Long id,
            @Valid @RequestBody GradeSubmissionDTO gradeDTO) {
        var submission = submissionService.gradeSubmission(id, gradeDTO.getScore(), gradeDTO.getFeedback());
        return ResponseEntity.ok(mapToDTO(submission));
    }

    private SubmissionDTO mapToDTO(com.studyplatform.entity.Submission submission) {
        return SubmissionDTO.builder()
            .id(submission.getId())
            .assignmentId(submission.getAssignment() != null ? submission.getAssignment().getId() : null)
            .studentId(submission.getStudent() != null ? submission.getStudent().getId() : null)
            .studentName(submission.getStudent() != null ? submission.getStudent().getName() : null)
            .content(submission.getContent())
            .score(submission.getScore())
            .feedback(submission.getFeedback())
            .status(submission.getStatus().name())
            .submittedAt(submission.getSubmittedAt())
            .build();
    }
}

