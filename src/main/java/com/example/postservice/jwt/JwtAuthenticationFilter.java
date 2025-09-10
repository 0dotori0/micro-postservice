package com.example.postservice.jwt;

import com.example.microcore.constants.AuthConstants;
import com.example.microcore.constants.BaseConstants;
import com.example.microcore.enums.ResponseStatus;
import com.example.microcore.model.ResponseVO;
import com.example.postservice.domain.CustomUserDetails;
import com.example.postservice.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;
    private final ObjectMapper objectMapper;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getRequestURI();

        return AuthConstants.EXCLUDE_PATHS.stream().anyMatch(value ->
                path.startsWith(value) || path.contains(value));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException, JwtException {
        String authorizationHeader = request.getHeader(AuthConstants.HEADER_AUTHORIZATION);

        if ((!Objects.isNull(authorizationHeader)) && authorizationHeader.startsWith(
                AuthConstants.BEARER_PREFIX)) {
            String token = authorizationHeader.substring(7);
            if (jwtUtil.isAccessTokenInBlacklist(token)) {
                this.setResponse(response);
                return;
            }

            if (Objects.equals(token, BaseConstants.TEST_TOKEN)) {
                //Test Token일 경우 테스트 유저 생성
                CustomUserDetails userDetails = new CustomUserDetails(123456789L, "swaggertest",
                        "$2a$10$uWv3nfq3pas3Cwcqh1NPWeOVWjI3p5BGCXE3Bj82lWmJ1fL9Z2T62", "swaggertester",
                        "test@swagger.com", List.of(new SimpleGrantedAuthority("ROLE_USER")));
                this.authenticate(userDetails);
            } else {
                String username = jwtUtil.extractUsername(token);
                if ((!Objects.isNull(username)) && jwtUtil.isValidToken(token)) {
                    CustomUserDetails userDetails = (CustomUserDetails) userDetailsService.loadUserByUsername(
                            username);
                    this.authenticate(userDetails);
                }
            }
        }

        filterChain.doFilter(request, response);
    }

    private void authenticate(CustomUserDetails userDetails) {
        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities()
        );
        SecurityContextHolder.getContext().setAuthentication(authToken);
    }

    private void setResponse(HttpServletResponse response) throws IOException {
        ResponseVO responseVO = new ResponseVO(ResponseStatus.FORBIDDEN,
                ResponseStatus.FORBIDDEN.getMessage());

        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(responseVO));
    }
}
