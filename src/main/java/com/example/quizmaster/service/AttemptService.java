package com.example.quizmaster.service;

import com.example.quizmaster.entity.*;
import com.example.quizmaster.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AttemptService {

    private final AttemptRepository attemptRepository;
    private final AttemptAnswerRepository attemptAnswerRepository;
    private final QuestionRepository questionRepository;
    private final OptionItemRepository optionItemRepository;
    private final QuizRepository quizRepository;

    @Transactional
    public Attempt startAttempt(User user, Quiz quiz) {
        Attempt attempt = new Attempt();
        attempt.setUser(user);
        attempt.setQuiz(quiz);
        attempt.setStartTime(LocalDateTime.now());
        attempt.setStatus("in_progress");
        
        // Calculate total points
        List<Question> questions = questionRepository.findByQuizIdOrderByQuestionOrderAsc(quiz.getId());
        BigDecimal totalPoints = questions.stream()
                .map(q -> BigDecimal.valueOf(q.getPoints()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        attempt.setTotalPoints(totalPoints);
        
        return attemptRepository.save(attempt);
    }

    @Transactional
    public Attempt submitAttempt(UUID attemptId, Map<UUID, UUID> answers) {
        Attempt attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() -> new IllegalArgumentException("Attempt not found"));

        attempt.setEndTime(LocalDateTime.now());
        attempt.setStatus("submitted");

        // Check time limit
        Quiz quiz = attempt.getQuiz();
        if (quiz.getTimeLimitMinutes() != null) {
            long minutesElapsed = ChronoUnit.MINUTES.between(attempt.getStartTime(), attempt.getEndTime());
            if (minutesElapsed > quiz.getTimeLimitMinutes()) {
                attempt.setStatus("submitted_late");
            }
        }

        BigDecimal totalScore = BigDecimal.ZERO;

        // Process answers
        for (Map.Entry<UUID, UUID> entry : answers.entrySet()) {
            UUID questionId = entry.getKey();
            UUID chosenOptionId = entry.getValue();

            Question question = questionRepository.findById(questionId)
                    .orElseThrow(() -> new IllegalArgumentException("Question not found"));

            OptionItem chosenOption = optionItemRepository.findById(chosenOptionId)
                    .orElseThrow(() -> new IllegalArgumentException("Option not found"));

            AttemptAnswer attemptAnswer = new AttemptAnswer();
            attemptAnswer.setAttempt(attempt);
            attemptAnswer.setQuestion(question);
            attemptAnswer.setChosenOption(chosenOption);
            attemptAnswer.setIsCorrect(chosenOption.getIsCorrect());

            BigDecimal pointsAwarded = chosenOption.getIsCorrect() 
                    ? BigDecimal.valueOf(question.getPoints()) 
                    : BigDecimal.ZERO;
            attemptAnswer.setPointsAwarded(pointsAwarded);

            totalScore = totalScore.add(pointsAwarded);
            attemptAnswerRepository.save(attemptAnswer);
        }

        attempt.setScore(totalScore);
        attempt.setStatus("graded");
        return attemptRepository.save(attempt);
    }

    public Optional<Attempt> getAttemptById(UUID id) {
        return attemptRepository.findById(id);
    }

    public List<Attempt> getAttemptsByUser(User user) {
        return attemptRepository.findByUserOrderByStartTimeDesc(user);
    }

    public List<Attempt> getAttemptsByQuiz(UUID quizId) {
        return attemptRepository.findByQuizId(quizId);
    }

    public List<AttemptAnswer> getAttemptAnswers(UUID attemptId) {
        return attemptAnswerRepository.findByAttemptId(attemptId);
    }

    public List<Attempt> getLeaderboard(UUID quizId) {
        return attemptRepository.findByQuizOrderByScoreDesc(quizRepository.findById(quizId)
                .orElseThrow(() -> new IllegalArgumentException("Quiz not found")));
    }

    public List<Attempt> getAllAttempts() {
        return attemptRepository.findAll();
    }
}
