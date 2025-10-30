package com.example.quizmaster.service;

import com.example.quizmaster.entity.*;
import com.example.quizmaster.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class QuizService {

    private final CategoryRepository categoryRepository;
    private final SubcategoryRepository subcategoryRepository;
    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final OptionItemRepository optionItemRepository;

    // Category operations
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public Optional<Category> getCategoryById(UUID id) {
        return categoryRepository.findById(id);
    }

    public Category saveCategory(Category category) {
        return categoryRepository.save(category);
    }

    public void deleteCategory(UUID id) {
        categoryRepository.deleteById(id);
    }

    // Subcategory operations
    public List<Subcategory> getAllSubcategories() {
        return subcategoryRepository.findAll();
    }

    public List<Subcategory> getSubcategoriesByCategory(UUID categoryId) {
        return subcategoryRepository.findByCategoryId(categoryId);
    }

    public Optional<Subcategory> getSubcategoryById(UUID id) {
        return subcategoryRepository.findById(id);
    }

    public Subcategory saveSubcategory(Subcategory subcategory) {
        return subcategoryRepository.save(subcategory);
    }

    public void deleteSubcategory(UUID id) {
        subcategoryRepository.deleteById(id);
    }

    // Quiz operations
    public List<Quiz> getAllQuizzes() {
        return quizRepository.findAll();
    }

    public List<Quiz> getQuizzesBySubcategory(UUID subcategoryId) {
        return quizRepository.findBySubcategoryId(subcategoryId);
    }

    public Optional<Quiz> getQuizById(UUID id) {
        return quizRepository.findById(id);
    }

    @Transactional
    public Quiz saveQuiz(Quiz quiz) {
        return quizRepository.save(quiz);
    }

    public void deleteQuiz(UUID id) {
        quizRepository.deleteById(id);
    }

    // Question operations
    public List<Question> getQuestionsByQuiz(UUID quizId) {
        return questionRepository.findByQuizIdOrderByQuestionOrderAsc(quizId);
    }

    public Optional<Question> getQuestionById(UUID id) {
        return questionRepository.findById(id);
    }

    @Transactional
    public Question saveQuestion(Question question) {
        Question saved = questionRepository.save(question);
        
        // Update quiz total_questions count
        Quiz quiz = saved.getQuiz();
        long questionCount = questionRepository.findByQuiz(quiz).size();
        quiz.setTotalQuestions((int) questionCount);
        quizRepository.save(quiz);
        
        return saved;
    }

    @Transactional
    public void deleteQuestion(UUID id) {
        Optional<Question> questionOpt = questionRepository.findById(id);
        if (questionOpt.isPresent()) {
            Quiz quiz = questionOpt.get().getQuiz();
            questionRepository.deleteById(id);
            
            // Update quiz total_questions count
            long questionCount = questionRepository.findByQuiz(quiz).size();
            quiz.setTotalQuestions((int) questionCount);
            quizRepository.save(quiz);
        }
    }

    // Option operations
    public List<OptionItem> getOptionsByQuestion(UUID questionId) {
        return optionItemRepository.findByQuestionId(questionId);
    }

    public Optional<OptionItem> getOptionById(UUID id) {
        return optionItemRepository.findById(id);
    }

    public OptionItem saveOption(OptionItem option) {
        return optionItemRepository.save(option);
    }

    public void deleteOption(UUID id) {
        optionItemRepository.deleteById(id);
    }

    public List<OptionItem> saveAllOptions(List<OptionItem> options) {
        return optionItemRepository.saveAll(options);
    }
}
