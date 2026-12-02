package com.ares.repository;

import com.ares.model.UserNotification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface UserNotificationRepository extends JpaRepository<UserNotification, Long> {
    List<UserNotification> findTop30ByUserIdOrderByCreatedAtDesc(Long userId);
    List<UserNotification> findByUserIdAndReadFalse(Long userId);
}
