package com.spongebob.magic_conch_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.spongebob.magic_conch_backend")
@EnableJpaRepositories(basePackages = "com.spongebob.magic_conch_backend.repository")
@EntityScan({"com.spongebob.magic_conch_backend.model", "com.spongebob.magic_conch_backend.entity"})
public class MagicConchBackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(MagicConchBackendApplication.class, args);
    }
}
