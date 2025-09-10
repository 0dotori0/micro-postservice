package com.example.postservice;

import com.example.microcore.constants.BaseConstants;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@ComponentScan(basePackages = {BaseConstants.DEFAULT_PACKAGE_PATH, "com.example.postservice"})
@EnableScheduling
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.example.postservice.client")
public class MicroPostserviceApplication {

    public static void main(String[] args) {
        SpringApplication.run(MicroPostserviceApplication.class, args);
    }

}
