package com.example.postservice.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import software.amazon.awssdk.auth.credentials.ContainerCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

@Configuration
@Slf4j
@PropertySource(value = {
        "classpath:config/aws.properties", "file:${home_path}/config/aws.properties"
}, ignoreResourceNotFound = true)
public class AwsS3Config {

    @Value("${aws.s3.region}")
    private String region;

    @Bean
    public S3Client s3Client() {
        return S3Client.builder()
                .region(Region.of(region))
                .credentialsProvider(ContainerCredentialsProvider.builder()
                        .asyncCredentialUpdateEnabled(true)
                        .build())
                .build();
    }
}
