package com.ait.app.dto;

public record OnboardingRequest(String role, String name, String email, String mobile, String password,
    String restaurantName, String description, Integer shopNo, String street, String area,
    String city, String state, String pincode, Double latitude, Double longitude,
    String vehicleType, String vehicleNumber) {}
