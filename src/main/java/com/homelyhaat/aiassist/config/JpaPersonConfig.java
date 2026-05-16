package com.homelyhaat.aiassist.config;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(basePackages = {
        "com.homelyhaat.aiassist.repository",
        "com.homelyhaat.auth.repository"
})
@EntityScan(basePackages = {
        "com.homelyhaat.aiassist.entity",
        "com.homelyhaat.auth.entity"
})
public class JpaPersonConfig {
}
