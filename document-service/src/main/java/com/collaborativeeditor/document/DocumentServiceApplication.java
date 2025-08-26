package com.collaborativeeditor.document;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {
    "com.collaborativeeditor.document",
    "com.collaborativeeditor.common"
})
@EntityScan("com.collaborativeeditor.document.entity")
@EnableJpaRepositories("com.collaborativeeditor.document.repository")
public class DocumentServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(DocumentServiceApplication.class, args);
    }
}
