package com.chenylnti.strainmanager.auth;

import com.chenylnti.strainmanager.common.BusinessException;
import com.chenylnti.strainmanager.identity.IdentityService;
import com.chenylnti.strainmanager.identity.User;
import com.chenylnti.strainmanager.identity.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final IdentityService identityService;
    private final AuthSessionService sessionService;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public LoginResponse login(LoginRequest request) {
        var user = userMapper.selectActiveByUsername(request.username());

        if (user == null) {
            throw new BusinessException(40101, "用户名或密码错误");
        }

        if (!"active".equalsIgnoreCase(user.getStatus())) {
            throw new BusinessException(40301, "账号已禁用");
        }

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BusinessException(40101, "用户名或密码错误");
        }

        var roles = identityService.findRoleCodesByUserId(user.getId());
        var permissions = identityService.findPermissionCodesByUserId(user.getId());
        var authenticatedUser = new AuthenticatedUser(
                user.getId(),
                user.getUsername(),
                user.getDisplayName(),
                roles,
                permissions
        );

        var now = OffsetDateTime.now();
        user.setLastLoginAt(now);
        user.setUpdatedAt(now);
        userMapper.updateById(user);

        var tokens = sessionService.createSession(authenticatedUser);
        return new LoginResponse(
                tokens.accessToken(),
                tokens.refreshToken(),
                sessionService.accessTokenExpiresInSeconds(),
                authenticatedUser
        );
    }

    public AuthenticatedUser currentUser(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof AuthenticatedUser user)) {
            throw new BusinessException(40101, "未登录或令牌失效");
        }

        return user;
    }

    public void logout(String accessToken) {
        if (accessToken == null || accessToken.isBlank()) {
            return;
        }

        sessionService.revokeAccessToken(accessToken);
    }
}
