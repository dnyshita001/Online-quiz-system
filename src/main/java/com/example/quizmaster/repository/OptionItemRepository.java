package com.example.quizmaster.repository;

import com.example.quizmaster.entity.OptionItem;
import com.example.quizmaster.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface OptionItemRepository extends JpaRepository<OptionItem, UUID> {
    List<OptionItem> findByQuestion(Question question);
    List<OptionItem> findByQuestionId(UUID questionId);
}
