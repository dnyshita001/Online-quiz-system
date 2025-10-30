package com.example.quizmaster.repository;

import com.example.quizmaster.entity.Attempt;
import com.example.quizmaster.entity.Quiz;
import com.example.quizmaster.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AttemptRepository extends JpaRepository<Attempt, UUID> {
    List<Attempt> findByUser(User user);
    List<Attempt> findByUserId(UUID userId);
    List<Attempt> findByQuiz(Quiz quiz);
    List<Attempt> findByQuizId(UUID quizId);
    List<Attempt> findByUserOrderByStartTimeDesc(User user);
    List<Attempt> findByQuizOrderByScoreDesc(Quiz quiz);
}
