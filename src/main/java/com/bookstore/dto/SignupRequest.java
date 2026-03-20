package com.bookstore.dto;

import com.bookstore.model.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for user registration request
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SignupRequest {

    private String name;

    private String email;

    private String password;

    private Role role;
}
