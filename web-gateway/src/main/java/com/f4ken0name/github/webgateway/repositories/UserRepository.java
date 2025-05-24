package com.f4ken0name.github.webgateway.repositories;


import com.f4ken0name.github.webgateway.models.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;
@RestController

public interface UserRepository extends JpaRepository<User, Long>, UserDetailsService {
    Optional<User> findByUsername(String username);
    @EntityGraph(attributePaths = "owner")
    Optional<User> findWithOwnerByUsername(String username);
    @Override
    default UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));
    }
}