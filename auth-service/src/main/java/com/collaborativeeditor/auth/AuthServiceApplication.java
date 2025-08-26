package com.collaborativeeditor.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {
    "com.collaborativeeditor.auth",
    "com.collaborativeeditor.common"
})
@EntityScan("com.collaborativeeditor.auth.entity")
@EnableJpaRepositories("com.collaborativeeditor.auth.repository")
public class AuthServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }
}
