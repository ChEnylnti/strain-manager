package com.chenylnti.strainmanager.system;

import com.chenylnti.strainmanager.backup.BackupService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.OffsetDateTime;
import java.util.ArrayList;

@Service
@RequiredArgsConstructor
public class SystemStatusService {

    private final JdbcTemplate jdbcTemplate;
    private final StringRedisTemplate redisTemplate;
    private final RestClient.Builder restClientBuilder;
    private final BackupService backupService;

    public SystemStatusVO status() {
        var components = new ArrayList<ComponentStatusVO>();

        components.add(checkDatabase());
        components.add(checkRedis());
        components.add(checkMinio());

        return new SystemStatusVO(
                "UP",
                components.get(0).status(),
                components.get(1).status(),
                components.get(2).status(),
                latestBackupText(),
                OffsetDateTime.now(),
                components
        );
    }

    private String latestBackupText() {
        var latest = backupService.latestSuccess();

        if (latest == null) {
            return "暂无备份记录";
        }

        return latest.getFileName() + " / " + latest.getCreatedAt();
    }

    private ComponentStatusVO checkDatabase() {
        try {
            var result = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            return new ComponentStatusVO("PostgreSQL", "UP", "SELECT 1 = " + result);
        } catch (Exception exception) {
            return new ComponentStatusVO("PostgreSQL", "DOWN", exception.getMessage());
        }
    }

    private ComponentStatusVO checkRedis() {
        try {
            var pong = redisTemplate.getConnectionFactory().getConnection().ping();
            return new ComponentStatusVO("Redis", "UP", pong);
        } catch (Exception exception) {
            return new ComponentStatusVO("Redis", "DOWN", exception.getMessage());
        }
    }

    private ComponentStatusVO checkMinio() {
        try {
            restClientBuilder.build()
                    .get()
                    .uri("http://localhost:9000/minio/health/live")
                    .retrieve()
                    .toBodilessEntity();
            return new ComponentStatusVO("MinIO", "UP", "health/live");
        } catch (Exception exception) {
            return new ComponentStatusVO("MinIO", "DOWN", exception.getMessage());
        }
    }
}
