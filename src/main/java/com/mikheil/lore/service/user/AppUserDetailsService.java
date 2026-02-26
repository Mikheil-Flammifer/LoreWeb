package com.mikheil.lore.service.user;

import com.mikheil.lore.repository.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class AppUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {
        // Try to find by email first
        return userRepository.findByUserEmail(usernameOrEmail)
                .orElseGet(() ->
                        // If not found by email, try by username
                        userRepository.findByUserName(usernameOrEmail)
                                .orElseThrow(() -> new UsernameNotFoundException(
                                        "User not found with email or username: " + usernameOrEmail))
                );
    }
}
