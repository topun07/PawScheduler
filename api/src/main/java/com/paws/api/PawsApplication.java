package com.paws.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan("com.paws.api.model")
@EnableJpaRepositories("com.paws.api.repo")
public class PawsApplication {
    public static void main(String[] args) {
        SpringApplication.run(PawsApplication.class, args);
    }
}
