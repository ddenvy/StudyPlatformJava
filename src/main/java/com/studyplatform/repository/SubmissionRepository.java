package com.studyplatform.repository;

import com.studyplatform.entity.Submission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    List<Submission> findByAssignmentId(Long assignmentId);
    List<Submission> findByStudentId(Long studentId);
    Optional<Submission> findByStudentIdAndAssignmentId(Long studentId, Long assignmentId);
    boolean existsByStudentIdAndAssignmentId(Long studentId, Long assignmentId);
    
    @Query("SELECT s FROM Submission s LEFT JOIN FETCH s.student LEFT JOIN FETCH s.assignment WHERE s.assignment.id = :assignmentId")
    List<Submission> findByAssignmentIdWithDetails(@Param("assignmentId") Long assignmentId);
}

