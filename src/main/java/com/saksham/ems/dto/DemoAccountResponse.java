package com.saksham.ems.dto;

/** Read-only demo login shown on the login page (only when the demo account is enabled). */
public record DemoAccountResponse(boolean enabled, String username, String password) {
}
