package com.example.postservice.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Collection;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

@Getter
@AllArgsConstructor
@ToString
@Schema(description = "Custom Security 사용자 정보")
public class CustomUserDetails implements UserDetails {

    private Long userId;

    private String loginId;

    private String password;

    private String name;

    private String email;

    private final Collection<? extends GrantedAuthority> authorities;

    public CustomUserDetails(Long id, String loginId, String password, String name, String email) {
        this(id, loginId, password, name, email, null);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return name;
    }
}
