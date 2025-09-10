package com.example.postservice.config;

import com.example.microcore.component.CustomMessageSource;
import com.example.microcore.component.MessageFileWatcher;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;
import java.util.Objects;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final ObjectMapper objectMapper;
    private final Environment environment;
    private final String rootPath;

    public WebConfig(ObjectMapper objectMapper, Environment environment) {
        this.objectMapper = objectMapper;
        this.environment = environment;
        this.rootPath = this.environment.getProperty("message.properties.root-path");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/resources/**").addResourceLocations("/resources/");

        try {
            DefaultResourceLoader defaultResourceLoader = new DefaultResourceLoader();
            File messageFileDir = defaultResourceLoader.getResource("file:" + rootPath + "messages")
                    .getFile();
            registry.addResourceHandler("/messages/**").addResourceLocations(messageFileDir.exists() ?
                    "file:" + messageFileDir.getPath() + "/message" : "classpath:messages/message");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public MappingJackson2HttpMessageConverter mappingJackson2HttpMessageConverter() {
        objectMapper.getFactory().setCharacterEscapes(new HTMLCharacterEscapes());

        return new MappingJackson2HttpMessageConverter(objectMapper);
    }

    @Bean
    public CustomMessageSource messageSource() {
        String path = Objects.isNull(rootPath) ? null : rootPath;

        return new CustomMessageSource(path);
    }

    @Bean
    public MessageFileWatcher messageFileWatcher() {
        String path = Objects.isNull(rootPath) ? null : rootPath;

        return new MessageFileWatcher(messageSource(), path);
    }
}
