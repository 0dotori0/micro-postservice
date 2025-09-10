package com.example.postservice.config;

import com.example.postservice.property.MongoDBProperty;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.config.AbstractMongoClientConfiguration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.core.MongoTemplate;

@Configuration
@RequiredArgsConstructor
@EnableMongoAuditing
@Profile("!test")
public class MongoDBConfig extends AbstractMongoClientConfiguration {

    private final MongoDBProperty mongoDBProperty;

    @Override
    public String getDatabaseName() {
        return mongoDBProperty.getDatabaseName();
    }

    @Bean
    public MongoClient mongoClient() {
        return MongoClients.create(this.createConnectionString());
    }

    @Bean
    public MongoTemplate mongoTemplate(MongoClient mongoClient) {
        return new MongoTemplate(mongoClient, mongoDBProperty.getDatabaseName());
    }

    private String createConnectionString() {
        return "mongodb://" + mongoDBProperty.getUserName() + ":" + mongoDBProperty.getPassword()
                + "@" + mongoDBProperty.getUrl() + "/"
                + mongoDBProperty.getDatabaseName()
                + "?authSource=admin"
                + "&replicaSet=" + mongoDBProperty.getReplicaSetName();
    }
}


