package com.example.quizmaster.repository;

import com.example.quizmaster.entity.Quiz;
import com.example.quizmaster.entity.Subcategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface QuizRepository extends JpaRepository<Quiz, UUID> {
    List<Quiz> findBySubcategory(Subcategory subcategory);
    List<Quiz> findBySubcategoryId(UUID subcategoryId);
}
