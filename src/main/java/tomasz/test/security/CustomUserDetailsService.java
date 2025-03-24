package tomasz.test.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import tomasz.test.models.User;
import tomasz.test.repositories.userRepository.CustomUserRepository;
import tomasz.test.repositories.userRepository.UserRepository;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomUserDetailsService implements UserDetailsService {

        private final CustomUserRepository userRepository;

        @Override
        public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
                User user = userRepository.findByUsername(username)
                                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

                log.info("Loading user: {} with password hash: {}", username, user.getPassword());
                log.info("User roles: {}", user.getRoles());

                var authorities = user.getRoles().stream()
                                .map(SimpleGrantedAuthority::new)
                                .peek(authority -> log.info("Granted authority: {}", authority))
                                .toList();

                return org.springframework.security.core.userdetails.User
                                .withUsername(username)
                                .password(user.getPassword())
                                .authorities(authorities)
                                .build();
        }
}