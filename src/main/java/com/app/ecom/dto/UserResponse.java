package com.app.ecom.dto;

import com.app.ecom.model.UserRole;
import lombok.Data;

@Data
public class UserResponse {

    private Long id;
    private String firstName;
    private String lastName;
    private String username;
    private String email;
    private String contact;
    private UserRole userRole = UserRole.ADMIN;
    private AddressDTO address;
}
