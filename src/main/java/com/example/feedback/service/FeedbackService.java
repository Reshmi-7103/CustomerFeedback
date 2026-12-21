package com.example.feedback.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.feedback.entity.AppUser;
import com.example.feedback.entity.Feedback;
import com.example.feedback.repository.FeedbackRepository;
import com.example.feedback.repository.UserRepository;

@Service
public class FeedbackService {

    @Autowired
    FeedbackRepository feedbackRepo;

    @Autowired
    UserRepository userRepo;

    // CREATE
    public Feedback addFeedback(Long userId, String message) {

        AppUser user = userRepo.findById(userId).orElse(null);

        if (user == null) {
            return null;
        }

        if (feedbackRepo.findByUserId(userId).isPresent()) {
            return null;
        }

        Feedback feedback = new Feedback();

        feedback.setUser(user);
        feedback.setMessage(message);

        return feedbackRepo.save(feedback);
    }

    // READ ALL
    public List<Feedback> getAllFeedback() {
        return feedbackRepo.findAll();
    }

    // READ BY ID
    public Feedback getFeedbackById(Long id) {
        return feedbackRepo.findById(id).orElse(null);
    }

    // UPDATE
    public Feedback updateFeedback(Long id, String message) {

        Feedback feedback = feedbackRepo.findById(id).orElse(null);

        if (feedback != null) {
            feedback.setMessage(message);
            return feedbackRepo.save(feedback);
        }

        return null;
    }

    // DELETE
    public void deleteFeedback(Long id) {
        feedbackRepo.deleteById(id);
    }
}