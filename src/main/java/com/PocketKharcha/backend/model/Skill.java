package com.PocketKharcha.backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "skills")
public class Skill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Title is required")
    @Size(min = 5, max = 100, message = "Title must be between 5 and 100 characters")
    @Column(nullable = false)
    private String title;

    @NotBlank(message = "Description is required")
    @Size(min = 10, max = 1000, message = "Description must be between 10 and 1000 characters")
    @Column(nullable = false, length = 1000)
    private String description;

    @NotBlank(message = "Category is required")
    @Column(nullable = false)
    private String category;

    @NotNull(message = "Price is required")
    @Min(value = 10, message = "Price must be at least ₹10")
    @Max(value = 100000, message = "Price cannot exceed ₹1,00,000")
    @Column(nullable = false)
    private Double price;

    @NotBlank(message = "Delivery time is required")
    @Column(nullable = false)
    private String deliveryTime;

    private String skillType;
    private String deliveryMethod;
    private String whatIsIncluded;
    private String extraWorkPolicy;
    private String priceUnit;
    private String city;
    private String state;

    @NotNull(message = "Seller ID is required")
    @Column(nullable = false)
    private Long sellerId;

    @NotBlank(message = "Seller name is required")
    @Column(nullable = false)
    private String sellerName;

    @NotBlank(message = "Seller email is required")
    @Column(nullable = false)
    private String sellerEmail;

    private String sellerPhone;
    private String sellerCity;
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