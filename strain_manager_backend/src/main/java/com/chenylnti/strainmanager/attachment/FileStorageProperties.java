package com.chenylnti.strainmanager.attachment;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "strain.file-storage")
public record FileStorageProperties(
        String uploadDir
) {
}
