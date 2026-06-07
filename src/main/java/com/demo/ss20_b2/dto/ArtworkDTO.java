package com.demo.ss20_b2.dto;

public record ArtworkDTO(
        Long id,
        String title,
        String description,
        Boolean published,
        Long ownerId,
        String ownerUsername
) {
}
