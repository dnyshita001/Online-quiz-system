package com.example.quizmaster.controller;

import com.example.quizmaster.entity.*;
import com.example.quizmaster.service.AttemptService;
import com.example.quizmaster.service.QuizService;
import com.example.quizmaster.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
@RequestMapping("/quiz")
@RequiredArgsConstructor
public class QuizController {

    private final QuizService quizService;
    private final UserService userService;
    private final AttemptService attemptService;

    @GetMapping("/{quizId}")
    public String quizDetails(@PathVariable UUID quizId, Model model) {
        Quiz quiz = quizService.getQuizById(quizId)
                .orElseThrow(() -> new IllegalArgumentException("Quiz not found"));
        
        model.addAttribute("quiz", quiz);
        return "quiz/details";
    }

    @PostMapping("/{quizId}/start")
    public String startQuiz(@PathVariable UUID quizId, 
                          Authentication authentication,
                          Model model) {
        User user = userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("User not found"));
        
        Quiz quiz = quizService.getQuizById(quizId)
                .orElseThrow(() -> new IllegalArgumentException("Quiz not found"));
        
        Attempt attempt = attemptService.startAttempt(user, quiz);
        
        return "redirect:/quiz/take/" + attempt.getId();
    }

    @GetMapping("/take/{attemptId}")
    public String takeQuiz(@PathVariable UUID attemptId, 
                         Authentication authentication,
                         Model model) {
        User user = userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("User not found"));
        
        Attempt attempt = attemptService.getAttemptById(attemptId)
                .orElseThrow(() -> new IllegalArgumentException("Attempt not found"));
        
        // Security check
        if (!attempt.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Unauthorized access");
        }
        
        // Check if already submitted
        if (!"in_progress".equals(attempt.getStatus())) {
            return "redirect:/student/attempts/" + attemptId;
        }
        
        List<Question> questions = quizService.getQuestionsByQuiz(attempt.getQuiz().getId());
        Map<UUID, List<OptionItem>> questionOptions = new HashMap<>();
        
        for (Question question : questions) {
            List<OptionItem> options = quizService.getOptionsByQuestion(question.getId());
            questionOptions.put(question.getId(), options);
        }
        
        model.addAttribute("attempt", attempt);
        model.addAttribute("questions", questions);
        model.addAttribute("questionOptions", questionOptions);
        return "quiz/take";
    }

    @PostMapping("/submit/{attemptId}")
    public String submitQuiz(@PathVariable UUID attemptId,
                           @RequestParam Map<String, String> params,
                           Authentication authentication) {
        User user = userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("User not found"));
        
        Attempt attempt = attemptService.getAttemptById(attemptId)
                .orElseThrow(() -> new IllegalArgumentException("Attempt not found"));
        
        // Security check
        if (!attempt.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Unauthorized access");
        }
        
        // Parse answers from request params
        Map<UUID, UUID> answers = new HashMap<>();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (entry.getKey().startsWith("question_")) {
                UUID questionId = UUID.fromString(entry.getKey().replace("question_", ""));
                UUID optionId = UUID.fromString(entry.getValue());
                answers.put(questionId, optionId);
            }
        }
        
        attemptService.submitAttempt(attemptId, answers);
        
        return "redirect:/quiz/result/" + attemptId;
    }

    @GetMapping("/result/{attemptId}")
    public String quizResult(@PathVariable UUID attemptId,
                           Authentication authentication,
                           Model model) {
        User user = userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("User not found"));
        
        Attempt attempt = attemptService.getAttemptById(attemptId)
                .orElseThrow(() -> new IllegalArgumentException("Attempt not found"));
        
        // Security check
        if (!attempt.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Unauthorized access");
        }
        
        List<AttemptAnswer> answers = attemptService.getAttemptAnswers(attemptId);
        
        // Get correct answers for review
        Map<UUID, OptionItem> correctAnswers = new HashMap<>();
        for (AttemptAnswer aa : answers) {
            List<OptionItem> options = quizService.getOptionsByQuestion(aa.getQuestion().getId());
            for (OptionItem option : options) {
                if (option.getIsCorrect()) {
                    correctAnswers.put(aa.getQuestion().getId(), option);
                    break;
                }
            }
        }
        
        double percentage = attempt.getTotalPoints().doubleValue() > 0 
                ? (attempt.getScore().doubleValue() / attempt.getTotalPoints().doubleValue()) * 100 
                : 0;
        
        model.addAttribute("attempt", attempt);
        model.addAttribute("answers", answers);
        model.addAttribute("correctAnswers", correctAnswers);
        model.addAttribute("percentage", percentage);
        return "quiz/result";
    }

    @GetMapping("/{quizId}/leaderboard")
    public String leaderboard(@PathVariable UUID quizId, Model model) {
        Quiz quiz = quizService.getQuizById(quizId)
                .orElseThrow(() -> new IllegalArgumentException("Quiz not found"));
        
        List<Attempt> leaderboard = attemptService.getLeaderboard(quizId);
        
        model.addAttribute("quiz", quiz);
        model.addAttribute("leaderboard", leaderboard);
        return "quiz/leaderboard";
    }
}
