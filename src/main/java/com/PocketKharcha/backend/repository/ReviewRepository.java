package com.PocketKharcha.backend.repository;

import com.PocketKharcha.backend.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findBySkillId(Long skillId);
    List<Review> findBySellerId(Long sellerId);
    boolean existsBySkillIdAndBuyerId(Long skillId, Long buyerId);
}
