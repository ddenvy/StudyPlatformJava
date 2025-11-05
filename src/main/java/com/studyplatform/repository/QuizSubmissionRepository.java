package com.studyplatform.repository;

import com.studyplatform.entity.QuizSubmission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuizSubmissionRepository extends JpaRepository<QuizSubmission, Long> {
    List<QuizSubmission> findByQuiz_Id(Long quizId);
    List<QuizSubmission> findByStudent_Id(Long studentId);
    
    @Query("SELECT qs FROM QuizSubmission qs LEFT JOIN FETCH qs.student WHERE qs.quiz.id = :quizId")
    List<QuizSubmission> findByQuizIdWithStudents(@Param("quizId") Long quizId);
}
