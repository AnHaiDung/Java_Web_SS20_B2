package com.demo.ss20_b2.service;

import com.demo.ss20_b2.dto.ArtworkDTO;
import com.demo.ss20_b2.entity.Artwork;
import com.demo.ss20_b2.repository.ArtworkRepository;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ArtworkService {

    private final ArtworkRepository artworkRepository;

    @Transactional(readOnly = true)
    public List<ArtworkDTO> getArtworksForCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));

        List<Artwork> artworks = artworkRepository.findAll();

        return artworks.stream()
                .filter(artwork -> isAdmin
                        || Boolean.TRUE.equals(artwork.getPublished())
                        || artwork.getOwner().getUsername().equals(username))
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    private ArtworkDTO toDTO(Artwork artwork) {
        return new ArtworkDTO(
                artwork.getId(),
                artwork.getTitle(),
                artwork.getDescription(),
                artwork.getPublished(),
                artwork.getOwner().getId(),
                artwork.getOwner().getUsername()
        );
    }
}
