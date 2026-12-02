package com.saksham.ems.dto;

import java.util.List;

/** The logged-in user, e.g. { "username": "admin", "roles": ["ADMIN"] } */
public record AuthUserResponse(String username, List<String> roles) {
}
