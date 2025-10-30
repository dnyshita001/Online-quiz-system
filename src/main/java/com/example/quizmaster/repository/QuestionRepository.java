package com.example.quizmaster.repository;

import com.example.quizmaster.entity.Question;
import com.example.quizmaster.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface QuestionRepository extends JpaRepository<Question, UUID> {
    List<Question> findByQuiz(Quiz quiz);
    List<Question> findByQuizIdOrderByQuestionOrderAsc(UUID quizId);
}
