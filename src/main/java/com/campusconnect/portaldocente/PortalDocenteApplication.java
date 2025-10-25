package com.campusconnect.portaldocente;

import com.campusconnect.portaldocente.infrastructure.config.PortalDocenteProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableConfigurationProperties(PortalDocenteProperties.class)
@EnableScheduling
public class PortalDocenteApplication {
    public static void main(String[] args) {
        SpringApplication.run(PortalDocenteApplication.class, args);
    }
}
