package com.bookstore.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for JWT authentication response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JwtResponse {

    private String token;

    private String type;

    private String username;

    private String email;

    public JwtResponse(String token, String username, String email) {
        this.token = token;
        this.type = "Bearer";
        this.username = username;
        this.email = email;
    }
}
