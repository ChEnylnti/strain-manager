package com.chenylnti.strainmanager.system;

import com.chenylnti.strainmanager.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/system")
public class SystemStatusController {

    private final SystemStatusService statusService;

    @GetMapping("/status")
    @PreAuthorize("hasAuthority('system:view')")
    public ApiResponse<SystemStatusVO> status() {
        return ApiResponse.ok(statusService.status());
    }
}
