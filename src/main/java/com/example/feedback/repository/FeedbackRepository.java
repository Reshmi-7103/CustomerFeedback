package com.example.feedback.repository;

import com.example.feedback.entity.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FeedbackRepository
        extends JpaRepository<Feedback, Long> {

    Optional<Feedback> findByUserId(Long userId);
}

