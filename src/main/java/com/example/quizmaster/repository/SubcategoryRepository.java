package com.example.quizmaster.repository;

import com.example.quizmaster.entity.Subcategory;
import com.example.quizmaster.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SubcategoryRepository extends JpaRepository<Subcategory, UUID> {
    List<Subcategory> findByCategory(Category category);
    List<Subcategory> findByCategoryId(UUID categoryId);
}
