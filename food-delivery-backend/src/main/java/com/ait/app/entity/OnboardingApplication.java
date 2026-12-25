package com.ait.app.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.Instant;

@Entity
@Table(name = "onboarding_applications")
@Getter @Setter
public class OnboardingApplication {
    @Id private String id;
    @Column(nullable = false, unique = true) private String email;
    @Column(nullable = false, unique = true) private String mobile;
    private String name;
    private String role;
    @JsonIgnore private String passwordHash;
    private String status;
    private Instant createdAt;
    private Instant reviewedAt;
    private String reviewedBy;
    @Column(length = 1000) private String reviewNote;
    private Integer userId;
    private Long profileId;
    private String restaurantName;
    @Column(length = 1000) private String description;
    private Integer shopNo;
    private String street;
    private String area;
    private String city;
    private String state;
    private String pincode;
    private Double latitude;
    private Double longitude;
    private String vehicleType;
    private String vehicleNumber;
}
