package com.PocketKharcha.backend.controller;

import com.PocketKharcha.backend.model.Review;
import com.PocketKharcha.backend.model.Skill;
import com.PocketKharcha.backend.repository.ReviewRepository;
import com.PocketKharcha.backend.repository.SkillRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/reviews")
@CrossOrigin(origins = "http://localhost:3000")
public class ReviewController {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private SkillRepository skillRepository;

    // GET reviews for a skill
    @GetMapping("/skill/{skillId}")
    public ResponseEntity<List<Review>> getSkillReviews(@PathVariable Long skillId) {
        return ResponseEntity.ok(reviewRepository.findBySkillId(skillId));
    }

    // GET reviews for a seller
    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<List<Review>> getSellerReviews(@PathVariable Long sellerId) {
        return ResponseEntity.ok(reviewRepository.findBySellerId(sellerId));
    }

    // POST a review
    @PostMapping
    public ResponseEntity<Map<String, Object>> addReview(@RequestBody Review review) {
        Map<String, Object> response = new HashMap<>();

        // Check if already reviewed
        if (reviewRepository.existsBySkillIdAndBuyerId(review.getSkillId(), review.getBuyerId())) {
            response.put("success", false);
            response.put("message", "Tumne pehle se review de diya hai!");
            return ResponseEntity.badRequest().body(response);
        }

        // Save review
        Review saved = reviewRepository.save(review);

        // Update skill rating
        List<Review> allReviews = reviewRepository.findBySkillId(review.getSkillId());
        double avgRating = allReviews.stream()
            .mapToInt(Review::getRating)
            .average()
            .orElse(0.0);

        skillRepository.findById(review.getSkillId()).ifPresent(skill -> {
            skill.setRating(Math.round(avgRating * 10.0) / 10.0);
            skill.setTotalRatings(allReviews.size());
            skillRepository.save(skill);
        });

        response.put("success", true);
        response.put("message", "Review de diya! Shukriya 🙏");
        response.put("review", saved);
        return ResponseEntity.ok(response);
    }
}