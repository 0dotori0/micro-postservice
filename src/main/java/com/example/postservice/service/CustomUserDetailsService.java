package com.example.postservice.service;

import com.example.postservice.domain.CustomUserDetails;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

//    private final LoginMapper loginMapper;

    @Override
    public CustomUserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
//        CustomUserDetails customUserDetails = loginMapper.getLoginUserByEmail(email);
//
//        if (Objects.isNull(customUserDetails)) {
//            throw new UsernameNotFoundException("User not found with email: " + email);
//        }
//        return customUserDetails;

        return new CustomUserDetails(123456789L, "test",
                "$2a$10$uWv3nfq3pas3Cwcqh1NPWeOVWjI3p5BGCXE3Bj82lWmJ1fL9Z2T62", "swaggertester",
                "test@swagger.com", List.of(new SimpleGrantedAuthority("ROLE_USER")));
    }
}
