package com.f4ken0name.github.webgateway.dto;

import com.f4ken0name.github.webgateway.models.Role;

import java.util.Date;

public record RegisterRequest(String username, String password, String name, Date birthday, Role role) {
}
