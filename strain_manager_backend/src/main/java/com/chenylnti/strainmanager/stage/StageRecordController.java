package com.chenylnti.strainmanager.stage;

import com.chenylnti.strainmanager.common.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/projects/{projectId}/stages")
public class StageRecordController {

    private final StageRecordService stageRecordService;

    @GetMapping
    public ApiResponse<java.util.Map<Integer, StageRecordVO>> list(@PathVariable String projectId) {
        return ApiResponse.ok(stageRecordService.list(projectId));
    }

    @GetMapping("/{stageNo}")
    public ApiResponse<StageRecordVO> get(
            @PathVariable String projectId,
            @PathVariable Integer stageNo
    ) {
        return ApiResponse.ok(stageRecordService.get(projectId, stageNo));
    }

    @PutMapping("/{stageNo}")
    public ApiResponse<StageRecordVO> save(
            @PathVariable String projectId,
            @PathVariable Integer stageNo,
            @Valid @RequestBody StageRecordRequest request
    ) {
        return ApiResponse.ok(stageRecordService.save(projectId, stageNo, request));
    }
}
