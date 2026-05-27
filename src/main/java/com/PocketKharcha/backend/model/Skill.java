package com.PocketKharcha.backend.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "skills")
public class Skill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 1000)
    private String description;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private Double price;

    @Column(nullable = false)
    private String deliveryTime;

    // Skill type
    private String skillType; // digital, physical, both

    // Delivery method
    private String deliveryMethod; // online, inperson, bypost

    // Location (for physical skills)
    private String city;
    private String state;

    // Seller info
    @Column(nullable = false)
    private Long sellerId;

    @Column(nullable = false)
    private String sellerName;

    @Column(nullable = false)
    private String sellerEmail;

    private String sellerCity;

    // Rating
    private Double rating = 0.0;
    private Integer totalRatings = 0;

    private String status;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        status = "active";
    }
}