package com.ares.repository;

import com.ares.model.ProductQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProductQuestionRepository extends JpaRepository<ProductQuestion, Long> {
    List<ProductQuestion> findByProductIdAndVisibleTrueOrderByCreatedAtDesc(Long productId);
    List<ProductQuestion> findAllByOrderByCreatedAtDesc();
}
