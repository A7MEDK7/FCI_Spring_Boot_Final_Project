package com.clinic.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Composition root: it wires the API, Application, Domain and Infrastructure modules together.
 */
@SpringBootApplication(scanBasePackages = "com.clinic")
@EnableJpaRepositories(basePackages = "com.clinic.infrastructure.repositories")
@EntityScan(basePackages = "com.clinic.domain.entity")
public class ClinicSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(ClinicSystemApplication.class, args);
    }
}
