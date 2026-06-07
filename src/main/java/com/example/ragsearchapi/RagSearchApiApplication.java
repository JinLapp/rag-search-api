package com.example.ragsearchapi;

import com.example.ragsearchapi.config.IonosProperties;
import com.example.ragsearchapi.config.RagProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({
        IonosProperties.class,
        RagProperties.class
})
public class RagSearchApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(RagSearchApiApplication.class, args);
    }
}