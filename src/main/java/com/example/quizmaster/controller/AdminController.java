package com.example.quizmaster.controller;

import com.example.quizmaster.entity.*;
import com.example.quizmaster.service.AttemptService;
import com.example.quizmaster.service.QuizService;
import com.example.quizmaster.service.UserService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;
import java.util.UUID;
import jakarta.servlet.http.HttpServletResponse;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final QuizService quizService;
    private final UserService userService;
    private final AttemptService attemptService;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("categories", quizService.getAllCategories());
        model.addAttribute("quizzes", quizService.getAllQuizzes());
        model.addAttribute("students", userService.findAllStudents());
        return "admin/dashboard";
    }

    // Category Management
    @GetMapping("/categories")
    public String listCategories(Model model) {
        model.addAttribute("categories", quizService.getAllCategories());
        return "admin/categories";
    }

    @GetMapping("/categories/new")
    public String newCategory(Model model) {
        model.addAttribute("category", new Category());
        return "admin/category-form";
    }

    @PostMapping("/categories/save")
    public String saveCategory(@ModelAttribute Category category) {
        quizService.saveCategory(category);
        return "redirect:/admin/categories";
    }

    @GetMapping("/categories/edit/{id}")
    public String editCategory(@PathVariable UUID id, Model model) {
        Category category = quizService.getCategoryById(id)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));
        model.addAttribute("category", category);
        return "admin/category-form";
    }

    @GetMapping("/categories/delete/{id}")
    public String deleteCategory(@PathVariable UUID id) {
        quizService.deleteCategory(id);
        return "redirect:/admin/categories";
    }

    // Subcategory Management
    @GetMapping("/subcategories")
    public String listSubcategories(Model model) {
        model.addAttribute("subcategories", quizService.getAllSubcategories());
        model.addAttribute("categories", quizService.getAllCategories());
        return "admin/subcategories";
    }

    @GetMapping("/subcategories/new")
    public String newSubcategory(Model model) {
        model.addAttribute("subcategory", new Subcategory());
        model.addAttribute("categories", quizService.getAllCategories());
        return "admin/subcategory-form";
    }

    @PostMapping("/subcategories/save")
    public String saveSubcategory(@ModelAttribute Subcategory subcategory, @RequestParam UUID categoryId) {
        Category category = quizService.getCategoryById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));
        subcategory.setCategory(category);
        quizService.saveSubcategory(subcategory);
        return "redirect:/admin/subcategories";
    }

    @GetMapping("/subcategories/edit/{id}")
    public String editSubcategory(@PathVariable UUID id, Model model) {
        Subcategory subcategory = quizService.getSubcategoryById(id)
                .orElseThrow(() -> new IllegalArgumentException("Subcategory not found"));
        model.addAttribute("subcategory", subcategory);
        model.addAttribute("categories", quizService.getAllCategories());
        return "admin/subcategory-form";
    }

    @GetMapping("/subcategories/delete/{id}")
    public String deleteSubcategory(@PathVariable UUID id) {
        quizService.deleteSubcategory(id);
        return "redirect:/admin/subcategories";
    }

    // Quiz Management
    @GetMapping("/quizzes")
    public String listQuizzes(Model model) {
        model.addAttribute("quizzes", quizService.getAllQuizzes());
        return "admin/quizzes";
    }

    @GetMapping("/quizzes/new")
    public String newQuiz(Model model) {
        model.addAttribute("quiz", new Quiz());
        List<Subcategory> subcategories = quizService.getAllSubcategories();
        subcategories.sort((a, b) -> {
            int categoryCompare = a.getCategory().getTitle().compareTo(b.getCategory().getTitle());
            return categoryCompare != 0 ? categoryCompare : a.getTitle().compareTo(b.getTitle());
        });
        model.addAttribute("subcategories", subcategories);
        return "admin/quiz-form";
    }

    @PostMapping("/quizzes/save")
    public String saveQuiz(@ModelAttribute Quiz quiz, @RequestParam UUID subcategoryId) {
        Subcategory subcategory = quizService.getSubcategoryById(subcategoryId)
                .orElseThrow(() -> new IllegalArgumentException("Subcategory not found"));
        quiz.setSubcategory(subcategory);
        quizService.saveQuiz(quiz);
        return "redirect:/admin/quizzes";
    }

    @GetMapping("/quizzes/edit/{id}")
    public String editQuiz(@PathVariable UUID id, Model model) {
        Quiz quiz = quizService.getQuizById(id)
                .orElseThrow(() -> new IllegalArgumentException("Quiz not found"));
        List<Subcategory> subcategories = quizService.getAllSubcategories();
        subcategories.sort((a, b) -> {
            int categoryCompare = a.getCategory().getTitle().compareTo(b.getCategory().getTitle());
            return categoryCompare != 0 ? categoryCompare : a.getTitle().compareTo(b.getTitle());
        });
        model.addAttribute("quiz", quiz);
        model.addAttribute("subcategories", subcategories);
        return "admin/quiz-form";
    }

    @GetMapping("/quizzes/delete/{id}")
    public String deleteQuiz(@PathVariable UUID id) {
        quizService.deleteQuiz(id);
        return "redirect:/admin/quizzes";
    }

    // Question Management
    @GetMapping("/quizzes/{quizId}/questions")
    public String listQuestions(@PathVariable UUID quizId, Model model) {
        Quiz quiz = quizService.getQuizById(quizId)
                .orElseThrow(() -> new IllegalArgumentException("Quiz not found"));
        List<Question> questions = quizService.getQuestionsByQuiz(quizId);
        model.addAttribute("quiz", quiz);
        model.addAttribute("questions", questions);
        return "admin/questions";
    }

    @GetMapping("/quizzes/{quizId}/questions/new")
    public String newQuestion(@PathVariable UUID quizId, Model model) {
        Quiz quiz = quizService.getQuizById(quizId)
                .orElseThrow(() -> new IllegalArgumentException("Quiz not found"));
        Question question = new Question();
        question.setQuiz(quiz);
        model.addAttribute("question", question);
        model.addAttribute("quiz", quiz);
        return "admin/question-form";
    }

    @PostMapping("/questions/save")
    public String saveQuestion(@ModelAttribute Question question, @RequestParam UUID quizId) {
        Quiz quiz = quizService.getQuizById(quizId)
                .orElseThrow(() -> new IllegalArgumentException("Quiz not found"));
        question.setQuiz(quiz);
        quizService.saveQuestion(question);
        return "redirect:/admin/quizzes/" + quizId + "/questions";
    }

    @GetMapping("/questions/edit/{id}")
    public String editQuestion(@PathVariable UUID id, Model model) {
        Question question = quizService.getQuestionById(id)
                .orElseThrow(() -> new IllegalArgumentException("Question not found"));
        model.addAttribute("question", question);
        model.addAttribute("quiz", question.getQuiz());
        return "admin/question-form";
    }

    @GetMapping("/questions/delete/{id}")
    public String deleteQuestion(@PathVariable UUID id, @RequestParam UUID quizId) {
        quizService.deleteQuestion(id);
        return "redirect:/admin/quizzes/" + quizId + "/questions";
    }

    // Option Management
    @GetMapping("/questions/{questionId}/options")
    public String listOptions(@PathVariable UUID questionId, Model model) {
        Question question = quizService.getQuestionById(questionId)
                .orElseThrow(() -> new IllegalArgumentException("Question not found"));
        List<OptionItem> options = quizService.getOptionsByQuestion(questionId);
        model.addAttribute("question", question);
        model.addAttribute("options", options);
        return "admin/options";
    }

    @GetMapping("/questions/{questionId}/options/new")
    public String newOption(@PathVariable UUID questionId, Model model) {
        Question question = quizService.getQuestionById(questionId)
                .orElseThrow(() -> new IllegalArgumentException("Question not found"));
        OptionItem option = new OptionItem();
        option.setQuestion(question);
        model.addAttribute("option", option);
        model.addAttribute("question", question);
        return "admin/option-form";
    }

    @PostMapping("/options/save")
    public String saveOption(@ModelAttribute OptionItem option, @RequestParam UUID questionId) {
        Question question = quizService.getQuestionById(questionId)
                .orElseThrow(() -> new IllegalArgumentException("Question not found"));
        option.setQuestion(question);
        quizService.saveOption(option);
        return "redirect:/admin/questions/" + questionId + "/options";
    }

    @GetMapping("/options/edit/{id}")
    public String editOption(@PathVariable UUID id, Model model) {
        OptionItem option = quizService.getOptionById(id)
                .orElseThrow(() -> new IllegalArgumentException("Option not found"));
        model.addAttribute("option", option);
        model.addAttribute("question", option.getQuestion());
        return "admin/option-form";
    }

    @GetMapping("/options/delete/{id}")
    public String deleteOption(@PathVariable UUID id, @RequestParam UUID questionId) {
        quizService.deleteOption(id);
        return "redirect:/admin/questions/" + questionId + "/options";
    }

    // Student Progress
    @GetMapping("/students/progress")
    public String studentProgress(Model model) {
        List<User> students = userService.findAllStudents();
        model.addAttribute("students", students);
        return "admin/student-progress";
    }

    @GetMapping("/students/{studentId}/attempts")
    public String studentAttempts(@PathVariable UUID studentId, Model model) {
        User student = userService.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found"));
        List<Attempt> attempts = attemptService.getAttemptsByUser(student);
        model.addAttribute("student", student);
        model.addAttribute("attempts", attempts);
        return "admin/student-attempts";
    }

    // Quiz Results & Export
    @GetMapping("/quizzes/{quizId}/results")
    public String quizResults(@PathVariable UUID quizId, Model model) {
        Quiz quiz = quizService.getQuizById(quizId)
                .orElseThrow(() -> new IllegalArgumentException("Quiz not found"));
        List<Attempt> attempts = attemptService.getAttemptsByQuiz(quizId);
        model.addAttribute("quiz", quiz);
        model.addAttribute("attempts", attempts);
        return "admin/quiz-results";
    }

    @GetMapping("/quizzes/{quizId}/export-csv")
    public void exportQuizResults(@PathVariable UUID quizId, HttpServletResponse response) throws Exception {
        Quiz quiz = quizService.getQuizById(quizId)
                .orElseThrow(() -> new IllegalArgumentException("Quiz not found"));
        List<Attempt> attempts = attemptService.getAttemptsByQuiz(quizId);

        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=\"quiz_" + quiz.getTitle() + "_results.csv\"");

        PrintWriter writer = response.getWriter();
        writer.println("Student Name,Student Email,Score,Total Points,Percentage,Start Time,End Time,Status");

        for (Attempt attempt : attempts) {
            User student = attempt.getUser();
            double percentage = attempt.getTotalPoints().doubleValue() > 0 
                    ? (attempt.getScore().doubleValue() / attempt.getTotalPoints().doubleValue()) * 100 
                    : 0;
            writer.printf("%s,%s,%.2f,%.2f,%.2f%%,%s,%s,%s%n",
                    student.getName(),
                    student.getEmail(),
                    attempt.getScore(),
                    attempt.getTotalPoints(),
                    percentage,
                    attempt.getStartTime(),
                    attempt.getEndTime(),
                    attempt.getStatus());
        }

        writer.flush();
    }
}
