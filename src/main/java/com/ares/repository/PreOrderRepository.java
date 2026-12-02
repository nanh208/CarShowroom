package com.ares.repository;

import com.ares.model.PreOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PreOrderRepository extends JpaRepository<PreOrder, Long> {
    List<PreOrder> findByUserIdOrderByIdDesc(Long userId);
    List<PreOrder> findAllByOrderByIdDesc();
}
