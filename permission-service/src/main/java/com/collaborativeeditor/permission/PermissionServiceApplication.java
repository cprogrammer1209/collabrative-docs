package com.collaborativeeditor.permission;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {
    "com.collaborativeeditor.permission",
    "com.collaborativeeditor.common"
})
@EntityScan("com.collaborativeeditor.permission.entity")
@EnableJpaRepositories("com.collaborativeeditor.permission.repository")
public class PermissionServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(PermissionServiceApplication.class, args);
    }
}
