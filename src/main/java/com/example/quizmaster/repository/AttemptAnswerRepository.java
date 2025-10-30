package com.example.quizmaster.repository;

import com.example.quizmaster.entity.AttemptAnswer;
import com.example.quizmaster.entity.Attempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AttemptAnswerRepository extends JpaRepository<AttemptAnswer, UUID> {
    List<AttemptAnswer> findByAttempt(Attempt attempt);
    List<AttemptAnswer> findByAttemptId(UUID attemptId);
}
