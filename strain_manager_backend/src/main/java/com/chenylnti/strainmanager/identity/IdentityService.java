package com.chenylnti.strainmanager.identity;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class IdentityService {

    private final UserMapper userMapper;
    private final RoleMapper roleMapper;
    private final PermissionMapper permissionMapper;

    public List<UserSummaryVO> listUsers() {
        return userMapper.selectActiveUsers()
                .stream()
                .map(user -> UserSummaryVO.from(user, userMapper.selectRoleCodesByUserId(user.getId())))
                .toList();
    }

    public List<RoleSummaryVO> listRoles() {
        return roleMapper.selectAllRoles()
                .stream()
                .map(role -> RoleSummaryVO.from(role, roleMapper.selectPermissionCodesByRoleId(role.getId())))
                .toList();
    }

    public List<PermissionSummaryVO> listPermissions() {
        return permissionMapper.selectAllPermissions()
                .stream()
                .map(PermissionSummaryVO::from)
                .toList();
    }

    public List<String> findRoleCodesByUserId(String userId) {
        return userMapper.selectRoleCodesByUserId(userId);
    }

    public List<String> findPermissionCodesByUserId(String userId) {
        return userMapper.selectPermissionCodesByUserId(userId);
    }

    public long countUsers() {
        return userMapper.selectActiveUsers().size();
    }

    public long countRoles() {
        return roleMapper.selectAllRoles().size();
    }

    public long countPermissions() {
        return permissionMapper.selectAllPermissions().size();
    }
}
