package com.ares.repository;

import com.ares.model.ProductReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProductReviewRepository extends JpaRepository<ProductReview, Long> {
    List<ProductReview> findByProductIdAndApprovedTrueOrderByCreatedAtDesc(Long productId);
    List<ProductReview> findByApprovedTrue();
    List<ProductReview> findAllByOrderByCreatedAtDesc();
    boolean existsByProductIdAndUserId(Long productId, Long userId);
}
