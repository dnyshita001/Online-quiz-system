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

import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/student")
@RequiredArgsConstructor
public class StudentController {

    private final QuizService quizService;
    private final UserService userService;
    private final AttemptService attemptService;

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        User user = userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("User not found"));
        
        model.addAttribute("user", user);
        model.addAttribute("categories", quizService.getAllCategories());
        model.addAttribute("recentAttempts", attemptService.getAttemptsByUser(user));
        return "student/dashboard";
    }

    @GetMapping("/categories/{categoryId}")
    public String categoryDetails(@PathVariable UUID categoryId, Model model) {
        Category category = quizService.getCategoryById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));
        List<Subcategory> subcategories = quizService.getSubcategoriesByCategory(categoryId);
        
        model.addAttribute("category", category);
        model.addAttribute("subcategories", subcategories);
        return "student/category";
    }

    @GetMapping("/subcategories/{subcategoryId}")
    public String subcategoryDetails(@PathVariable UUID subcategoryId, Model model) {
        Subcategory subcategory = quizService.getSubcategoryById(subcategoryId)
                .orElseThrow(() -> new IllegalArgumentException("Subcategory not found"));
        List<Quiz> quizzes = quizService.getQuizzesBySubcategory(subcategoryId);
        
        model.addAttribute("subcategory", subcategory);
        model.addAttribute("quizzes", quizzes);
        return "student/subcategory";
    }

    @GetMapping("/progress")
    public String progress(Authentication authentication, Model model) {
        User user = userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("User not found"));
        
        List<Attempt> attempts = attemptService.getAttemptsByUser(user);
        model.addAttribute("attempts", attempts);
        return "student/progress";
    }

    @GetMapping("/attempts/{attemptId}")
    public String attemptDetails(@PathVariable UUID attemptId, 
                                Authentication authentication, 
                                Model model) {
        User user = userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("User not found"));
        
        Attempt attempt = attemptService.getAttemptById(attemptId)
                .orElseThrow(() -> new IllegalArgumentException("Attempt not found"));
        
        // Security check: ensure user owns this attempt
        if (!attempt.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Unauthorized access");
        }
        
        List<AttemptAnswer> answers = attemptService.getAttemptAnswers(attemptId);
        model.addAttribute("attempt", attempt);
        model.addAttribute("answers", answers);
        return "student/attempt-details";
    }
}
