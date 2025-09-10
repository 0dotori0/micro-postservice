package com.example.postservice.config;//package com.example.postservice.config;
//
//import com.mongodb.ConnectionString;
//import com.mongodb.MongoClientSettings;
//import com.mongodb.client.MongoClient;
//import com.mongodb.client.MongoClients;
//import com.example.postservice.common.property.MongoDBProperty;
//import jakarta.annotation.PreDestroy;
//import java.io.IOException;
//import java.net.ServerSocket;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.TestConfiguration;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Primary;
//import org.springframework.data.mongodb.core.MongoTemplate;
//
//@TestConfiguration
//public class EmbeddedMongoConfig {
//
//    @Autowired
//    private MongoDBProperty mongoDBProperty;
//
//
//    @Bean
//    public MongoClientSettings mongoClientSettings() {
//
//        ConnectionString connectionString = new ConnectionString("mongodb://" + mongoDBProperty.getHost() + ":"
//                + this.getRandomPort());
//        return MongoClientSettings.builder()
//                .applyConnectionString(connectionString)
//                .build();
//    }
//
//    @Bean
//    @Primary
//    public MongoClient mongoClient(MongoClientSettings mongoClientSettings) {
//        return MongoClients.create(mongoClientSettings);
//
//    }
//
//    @Bean
//    @Primary
//    public MongoTemplate mongoTemplate(MongoClient mongoClient) {
//        return new MongoTemplate(mongoClient, mongoDBProperty.getDatabaseName());
//    }
//
//    private int getRandomPort() {
//        try (ServerSocket socket = new ServerSocket(0)) {
//            socket.setReuseAddress(true);
//            return socket.getLocalPort();
//        } catch (IOException e) {
//            throw new RuntimeException("Failed to find free port", e);
//        }
//    }
//}
