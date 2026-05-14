package com.chenylnti.strainmanager.storage;

import com.chenylnti.strainmanager.common.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/storage")
public class StorageController {

    private final StorageService storageService;

    @GetMapping("/boxes")
    @PreAuthorize("hasAuthority('storage:manage')")
    public ApiResponse<List<StorageBoxVO>> boxes() {
        return ApiResponse.ok(storageService.listBoxes());
    }

    @PostMapping("/boxes")
    @PreAuthorize("hasAuthority('storage:manage')")
    public ApiResponse<StorageBoxVO> createBox(
            @Valid @RequestBody CreateStorageBoxRequest request,
            Authentication authentication
    ) {
        return ApiResponse.ok(storageService.createBox(request, authentication));
    }

    @PostMapping("/boxes/{boxId}/wells/{wellCode}")
    @PreAuthorize("hasAuthority('storage:manage')")
    public ApiResponse<StorageWellVO> placeProject(
            @PathVariable String boxId,
            @PathVariable String wellCode,
            @Valid @RequestBody PlaceWellRequest request,
            Authentication authentication
    ) {
        return ApiResponse.ok(storageService.placeProject(boxId, wellCode, request, authentication));
    }

    @DeleteMapping("/boxes/{boxId}/wells/{wellCode}")
    @PreAuthorize("hasAuthority('storage:manage')")
    public ApiResponse<Void> removeWell(
            @PathVariable String boxId,
            @PathVariable String wellCode
    ) {
        storageService.removeWell(boxId, wellCode);
        return ApiResponse.ok();
    }
}
