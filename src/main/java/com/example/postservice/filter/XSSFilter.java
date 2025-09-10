package com.example.postservice.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Objects;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class XSSFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        if ((!Objects.isNull(request.getContentType())) &&
                request.getContentType().toLowerCase().startsWith("multipart")) {
            XSSMultiPartRequestWrapper requestWrapper = new XSSMultiPartRequestWrapper(request);
            filterChain.doFilter(requestWrapper, response);
        } else {
            XSSRequestWrapper requestWrapper = new XSSRequestWrapper(request);
            filterChain.doFilter(requestWrapper, response);
        }

    }
}
