package org.example.b1.security.principal;

import lombok.RequiredArgsConstructor;
import org.example.b1.entity.User;
import org.example.b1.repository.UserRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserDetailService implements UserDetailsService {
    private final UserRepository userRepository;
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException(username));
        Collection<GrantedAuthority> collection= List.of(new SimpleGrantedAuthority("ROLE_"+user.getRole()));
        return UserPrincipal.builder().
                authorities(collection).
                user(user).
                build();
    }
}
