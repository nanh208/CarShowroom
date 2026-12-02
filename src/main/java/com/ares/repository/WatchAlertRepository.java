package com.ares.repository;

import com.ares.model.WatchAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface WatchAlertRepository extends JpaRepository<WatchAlert, Long> {
    List<WatchAlert> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<WatchAlert> findAllByOrderByCreatedAtDesc();
}
