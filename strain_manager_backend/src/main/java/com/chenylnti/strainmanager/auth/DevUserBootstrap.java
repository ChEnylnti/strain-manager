package com.chenylnti.strainmanager.auth;

import com.chenylnti.strainmanager.identity.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "strain.security", name = "dev-mode", havingValue = "true")
public class DevUserBootstrap implements ApplicationRunner {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        var user = userMapper.selectActiveByUsername("admin");

        if (user == null) {
            return;
        }

        if (!passwordEncoder.matches("123456", user.getPasswordHash())) {
            user.setPasswordHash(passwordEncoder.encode("123456"));
            user.setUpdatedAt(OffsetDateTime.now());
            userMapper.updateById(user);
        }
    }
}
