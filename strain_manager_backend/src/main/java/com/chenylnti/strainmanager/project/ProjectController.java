package com.chenylnti.strainmanager.project;

import com.chenylnti.strainmanager.common.ApiResponse;
import com.chenylnti.strainmanager.common.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;

    @GetMapping
    public ApiResponse<PageResponse<ProjectVO>> page(@Valid ProjectQueryRequest request) {
        return ApiResponse.ok(projectService.page(request));
    }

    @PostMapping
    public ApiResponse<ProjectVO> create(@Valid @RequestBody CreateProjectRequest request) {
        return ApiResponse.ok(projectService.create(request));
    }

    @GetMapping("/{id}")
    public ApiResponse<ProjectVO> get(@PathVariable String id) {
        return ApiResponse.ok(projectService.get(id));
    }

    @PutMapping("/{id}")
    public ApiResponse<ProjectVO> update(
            @PathVariable String id,
            @Valid @RequestBody UpdateProjectRequest request
    ) {
        return ApiResponse.ok(projectService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable String id) {
        projectService.delete(id);
        return ApiResponse.ok();
    }

    @PatchMapping("/{id}/stage")
    public ApiResponse<ProjectVO> updateStage(
            @PathVariable String id,
            @Valid @RequestBody UpdateProjectStageRequest request
    ) {
        return ApiResponse.ok(projectService.updateStage(id, request));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<ProjectVO> updateStatus(
            @PathVariable String id,
            @Valid @RequestBody UpdateProjectStatusRequest request
    ) {
        return ApiResponse.ok(projectService.updateStatus(id, request));
    }
}
