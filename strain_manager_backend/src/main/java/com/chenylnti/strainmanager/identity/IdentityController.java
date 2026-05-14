package com.chenylnti.strainmanager.identity;

import com.chenylnti.strainmanager.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class IdentityController {

    private final IdentityService identityService;

    @GetMapping("/users")
    @PreAuthorize("hasAuthority('user:manage')")
    public ApiResponse<List<UserSummaryVO>> users() {
        return ApiResponse.ok(identityService.listUsers());
    }

    @GetMapping("/roles")
    @PreAuthorize("hasAuthority('role:manage')")
    public ApiResponse<List<RoleSummaryVO>> roles() {
        return ApiResponse.ok(identityService.listRoles());
    }

    @GetMapping("/permissions")
    @PreAuthorize("hasAuthority('role:manage')")
    public ApiResponse<List<PermissionSummaryVO>> permissions() {
        return ApiResponse.ok(identityService.listPermissions());
    }
}
