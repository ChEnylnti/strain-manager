package com.chenylnti.strainmanager.stats;

import com.chenylnti.strainmanager.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/stats")
public class StatsController {

    private final StatsService statsService;

    @GetMapping("/overview")
    @PreAuthorize("hasAuthority('stats:view')")
    public ApiResponse<StatsOverviewVO> overview() {
        return ApiResponse.ok(statsService.overview());
    }
}
