package com.f4ken0name.github.dto;

import java.util.Date;

public record RegisterRequest(String username, String password, String name, Date birthday) {}
