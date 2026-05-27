package com.PocketKharcha.backend.controller;

import com.PocketKharcha.backend.model.Skill;
import com.PocketKharcha.backend.repository.SkillRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/skills")
@CrossOrigin(origins = "http://localhost:3000")
public class SkillController {

    @Autowired
    private SkillRepository skillRepository;

    // GET ALL SKILLS
    @GetMapping
    public ResponseEntity<List<Skill>> getAllSkills() {
        return ResponseEntity.ok(skillRepository.findByStatus("active"));
    }

    // GET SKILLS BY CATEGORY
    @GetMapping("/category/{category}")
    public ResponseEntity<List<Skill>> getByCategory(@PathVariable String category) {
        return ResponseEntity.ok(skillRepository.findByCategory(category));
    }

    // GET SKILLS BY SELLER
    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<List<Skill>> getBySeller(@PathVariable Long sellerId) {
        return ResponseEntity.ok(skillRepository.findBySellerId(sellerId));
    }

    // SEARCH SKILLS
    @GetMapping("/search/{keyword}")
    public ResponseEntity<List<Skill>> searchSkills(@PathVariable String keyword) {
        return ResponseEntity.ok(skillRepository.findByTitleContainingIgnoreCase(keyword));
    }
    
 // GET SKILL BY ID
    @GetMapping("/{id}")
    public ResponseEntity<Skill> getSkillById(@PathVariable Long id) {
        return skillRepository.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    // POST NEW SKILL
    @PostMapping
    public ResponseEntity<Map<String, Object>> addSkill(@RequestBody Skill skill) {
        Map<String, Object> response = new HashMap<>();
        Skill saved = skillRepository.save(skill);
        response.put("success", true);
        response.put("message", "Skill list ho gayi!");
        response.put("skill", saved);
        return ResponseEntity.ok(response);
    }

    // DELETE SKILL
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteSkill(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        skillRepository.deleteById(id);
        response.put("success", true);
        response.put("message", "Skill delete ho gayi!");
        return ResponseEntity.ok(response);
    }
}