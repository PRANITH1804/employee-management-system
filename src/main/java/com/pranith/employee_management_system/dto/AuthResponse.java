package com.pranith.employee_management_system.dto;

public record AuthResponse(String token, String username, String role) {
}