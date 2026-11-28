package com.crmlite.domains.contact.dto;

public record ContactPreviewDTO(
        String id,
        String firstName,
        String lastName,
        String phone,
        String email,
        String jobTitle,
        String preNameTitle
) {
}
