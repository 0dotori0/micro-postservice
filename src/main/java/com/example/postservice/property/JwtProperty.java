package com.example.postservice.property;

import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@Configuration
@PropertySource(value = {
        "classpath:config/jwt.properties",
        "file:${home_path}/config/jwt.properties"
}, ignoreResourceNotFound = true)
@Getter
@Setter
public class JwtProperty {

    @Value("${jwt.secret-key}")
    private String secretKey;

    @Value("${jwt.access.expired.time}")
    private int expiredTime;

    @Value("${jwt.refresh.expired.time}")
    private int refreshExpiredTime;
}
