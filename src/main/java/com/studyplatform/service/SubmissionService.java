package com.studyplatform.service;

import com.studyplatform.entity.Submission;
import com.studyplatform.entity.User;
import com.studyplatform.exception.DuplicateSubmissionException;
import com.studyplatform.exception.EntityNotFoundException;
import com.studyplatform.repository.SubmissionRepository;
import com.studyplatform.repository.AssignmentRepository;
import com.studyplatform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;

    @Transactional
    public Submission submitAssignment(Long assignmentId, Long studentId, String content) {
        if (submissionRepository.existsByStudentIdAndAssignmentId(studentId, assignmentId)) {
            throw new DuplicateSubmissionException("Student has already submitted this assignment");
        }

        User student = userRepository.findById(studentId)
            .orElseThrow(() -> new EntityNotFoundException("Student with id " + studentId + " not found"));
        
        if (student.getRole() != User.UserRole.STUDENT) {
            throw new IllegalArgumentException("User must be a student");
        }

        if (!assignmentRepository.existsById(assignmentId)) {
            throw new EntityNotFoundException("Assignment with id " + assignmentId + " not found");
        }

        Submission submission = Submission.builder()
            .assignment(assignmentRepository.getReferenceById(assignmentId))
            .student(student)
            .content(content)
            .status(Submission.SubmissionStatus.SUBMITTED)
            .build();

        return submissionRepository.save(submission);
    }

    @Transactional
    public Submission updateSubmission(Long id, Submission updatedSubmission) {
        Submission submission = getSubmissionById(id);
        if (updatedSubmission.getContent() != null) {
            submission.setContent(updatedSubmission.getContent());
        }
        return submissionRepository.save(submission);
    }

    @Transactional
    public Submission gradeSubmission(Long id, Integer score, String feedback) {
        Submission submission = getSubmissionById(id);
        submission.setScore(score);
        submission.setFeedback(feedback);
        submission.setStatus(Submission.SubmissionStatus.GRADED);
        return submissionRepository.save(submission);
    }

    public Submission getSubmissionById(Long id) {
        return submissionRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Submission with id " + id + " not found"));
    }

    public List<Submission> getSubmissionsByAssignment(Long assignmentId) {
        return submissionRepository.findByAssignmentIdWithDetails(assignmentId);
    }

    public List<Submission> getSubmissionsByStudent(Long studentId) {
        return submissionRepository.findByStudentId(studentId);
    }

    public boolean checkSubmissionExists(Long studentId, Long assignmentId) {
        return submissionRepository.existsByStudentIdAndAssignmentId(studentId, assignmentId);
    }
}

