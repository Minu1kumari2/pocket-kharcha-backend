package com.PocketKharcha.backend.repository;

import com.PocketKharcha.backend.model.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SkillRepository extends JpaRepository<Skill, Long> {
    List<Skill> findByCategory(String category);
    List<Skill> findBySellerId(Long sellerId);
    List<Skill> findByStatus(String status);
    List<Skill> findByTitleContainingIgnoreCase(String keyword);
}
