package com.example.postservice.property;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@Configuration
@PropertySource(value = {
        "classpath:config/mongodb.properties",
        "file:${home_path}/config/mongodb.properties"
}, ignoreResourceNotFound = true)
@ConfigurationProperties(prefix = "mongodb")
@Getter
@Setter
public class MongoDBProperty {

    private String userName;

    private String password;

    private String url;

    private String databaseName;

    private String replicaSetName;
}
