package com.demo.ss20_b2.config;

import com.demo.ss20_b2.entity.Account;
import com.demo.ss20_b2.entity.Artwork;
import com.demo.ss20_b2.entity.Role;
import com.demo.ss20_b2.repository.AccountRepository;
import com.demo.ss20_b2.repository.ArtworkRepository;
import com.demo.ss20_b2.repository.RoleRepository;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class DataSeeder {

    private final RoleRepository roleRepository;
    private final AccountRepository accountRepository;
    private final ArtworkRepository artworkRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner seedGalleryData() {
        return ignored -> {
            Role adminRole = roleRepository.findByRoleName("ROLE_ADMIN")
                    .orElseGet(() -> roleRepository.save(new Role(null, "ROLE_ADMIN")));
            Role artistRole = roleRepository.findByRoleName("ROLE_ARTIST")
                    .orElseGet(() -> roleRepository.save(new Role(null, "ROLE_ARTIST")));

            Account admin = createAccountIfMissing("admin", "123456", Set.of(adminRole));
            Account artistOne = createAccountIfMissing("artist1", "123456", Set.of(artistRole));
            Account artistTwo = createAccountIfMissing("artist2", "123456", Set.of(artistRole));

            if (artworkRepository.count() == 0) {
                List<Artwork> artworks = List.of(
                        new Artwork(null, "Morning Light", "Tac pham da xuat ban cua artist1", true, artistOne),
                        new Artwork(null, "Hidden Sketch", "Tac pham an cua artist1", false, artistOne),
                        new Artwork(null, "Blue City", "Tac pham da xuat ban cua artist2", true, artistTwo),
                        new Artwork(null, "Private Study", "Tac pham an cua artist2", false, artistTwo),
                        new Artwork(null, "Curator Note", "Tac pham noi bo cua admin", false, admin)
                );
                artworkRepository.saveAll(artworks);
            }
        };
    }

    private Account createAccountIfMissing(String username, String rawPassword, Set<Role> roles) {
        return accountRepository.findByUsername(username)
                .orElseGet(() -> {
                    Account account = new Account();
                    account.setUsername(username);
                    account.setPassword(passwordEncoder.encode(rawPassword));
                    account.setActive(true);
                    account.setRoles(new LinkedHashSet<>(roles));
                    return accountRepository.save(account);
                });
    }
}
