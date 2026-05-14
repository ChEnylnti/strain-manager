package com.chenylnti.strainmanager;

import com.chenylnti.strainmanager.attachment.FileStorageProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(FileStorageProperties.class)
public class StrainManagerBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(StrainManagerBackendApplication.class, args);
    }
}
