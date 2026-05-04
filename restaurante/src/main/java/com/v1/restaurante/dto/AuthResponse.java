package com.v1.restaurante.dto;

import java.util.List;

public record AuthResponse(String JWT, List<String> roles) {
}
