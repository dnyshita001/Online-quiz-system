package com.example.quizmaster.controller;

import com.example.quizmaster.entity.User;
import com.example.quizmaster.service.QuizService;
import com.example.quizmaster.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final QuizService quizService;
    private final UserService userService;

    @GetMapping("/")
    public String home(Authentication authentication, Model model) {
        // Redirect to login if not authenticated
        if (authentication == null || !authentication.isAuthenticated() || 
            authentication.getPrincipal().equals("anonymousUser")) {
            return "redirect:/student/login";
        }
        
        // If authenticated, show the dashboard with quizzes
        model.addAttribute("categories", quizService.getAllCategories());
        model.addAttribute("quizzes", quizService.getAllQuizzes());
        return "index";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication) {
        if (authentication == null) {
            return "redirect:/login";
        }

        User user = userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("User not found"));

        if (user.isAdmin()) {
            return "redirect:/admin/dashboard";
        } else {
            return "redirect:/student/dashboard";
        }
    }
}
