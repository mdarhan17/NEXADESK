package com.nexadesk.notification.repository;

import com.nexadesk.notification.entity.Notification;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    Page<Notification>
        findByUser_IdOrderByCreatedAtDescIdDesc(
            Long userId,
            Pageable pageable
        );

    Page<Notification>
        findByUser_IdAndReadFalseOrderByCreatedAtDescIdDesc(
            Long userId,
            Pageable pageable
        );

    long countByUser_IdAndReadFalse(Long userId);

    Optional<Notification> findByIdAndUser_Id(
        Long id,
        Long userId
    );
}