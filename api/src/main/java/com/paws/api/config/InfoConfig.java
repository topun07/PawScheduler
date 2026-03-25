// src/main/java/com/paws/api/config/InfoConfig.java
package com.paws.api.config;

import org.springframework.boot.actuate.info.Info;
import org.springframework.boot.actuate.info.InfoContributor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class InfoConfig {
    @Bean
    public InfoContributor envInfoContributor() {
        return builder -> builder.withDetail("environment", "dev");
    }
}
