package com.civicconnect.security;

import com.civicconnect.repository.UserRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository users;
    public CustomUserDetailsService(UserRepository users){this.users=users;}
    @Override public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return new UserPrincipal(users.findByEmail(username).orElseThrow(() -> new UsernameNotFoundException("User not found")));
    }
}
