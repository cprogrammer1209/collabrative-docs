package com.collaborativeeditor.export;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {
    "com.collaborativeeditor.export",
    "com.collaborativeeditor.common"
})
@EntityScan("com.collaborativeeditor.export.entity")
@EnableJpaRepositories("com.collaborativeeditor.export.repository")
public class ExportServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ExportServiceApplication.class, args);
    }
}
