package com.example.postservice.property;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@Configuration
@PropertySource(value = {
        "classpath:config/redis.properties",
        "file:${home_path}/config/redis.properties"
}, ignoreResourceNotFound = true)
@ConfigurationProperties(prefix = "redis")
@Getter
@Setter
public class RedisProperty {

    private String host;

    private int port;

    private String password;
}
