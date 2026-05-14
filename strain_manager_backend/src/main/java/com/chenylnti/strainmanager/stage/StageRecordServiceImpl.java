package com.chenylnti.strainmanager.stage;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chenylnti.strainmanager.common.BusinessException;
import com.chenylnti.strainmanager.project.ProjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StageRecordServiceImpl implements StageRecordService {

    private final ProjectMapper projectMapper;
    private final ProjectStageRecordMapper stageRecordMapper;

    @Override
    public StageRecordVO get(String projectId, Integer stageNo) {
        validateStageNo(stageNo);
        requireProject(projectId);

        return StageRecordVO.from(findRecord(projectId, stageNo));
    }

    @Override
    @Transactional
    public StageRecordVO save(String projectId, Integer stageNo, StageRecordRequest request) {
        validateStageNo(stageNo);
        requireProject(projectId);

        var now = OffsetDateTime.now();
        var record = findRecord(projectId, stageNo);
        var isNew = record == null;

        if (isNew) {
            record = new ProjectStageRecord();
            record.setId(UUID.randomUUID().toString());
            record.setProjectId(projectId);
            record.setStageNo(stageNo);
            record.setCreatedAt(now);
        }

        record.setMethod(request.method());
        record.setDescription(request.description());
        record.setPreservationId(request.preservationId());
        record.setPreservationDate(request.preservationDate());
        record.setPayload(request.payload() == null ? Map.of() : request.payload());
        record.setUpdatedAt(now);

        if (isNew) {
            stageRecordMapper.insert(record);
        } else {
            stageRecordMapper.updateById(record);
        }

        return StageRecordVO.from(record);
    }

    @Override
    public Map<Integer, StageRecordVO> list(String projectId) {
        requireProject(projectId);

        return stageRecordMapper.selectList(new LambdaQueryWrapper<ProjectStageRecord>()
                        .orderByAsc(ProjectStageRecord::getStageNo)
                        .eq(ProjectStageRecord::getProjectId, projectId))
                .stream()
                .collect(java.util.stream.Collectors.toMap(
                        ProjectStageRecord::getStageNo,
                        StageRecordVO::from,
                        (left, right) -> right,
                        LinkedHashMap::new
                ));
    }

    private ProjectStageRecord findRecord(String projectId, Integer stageNo) {
        return stageRecordMapper.selectOne(new LambdaQueryWrapper<ProjectStageRecord>()
                .eq(ProjectStageRecord::getProjectId, projectId)
                .eq(ProjectStageRecord::getStageNo, stageNo));
    }

    private void requireProject(String projectId) {
        var project = projectMapper.selectById(projectId);

        if (project == null || project.getDeletedAt() != null) {
            throw new BusinessException(40401, "项目不存在");
        }
    }

    private void validateStageNo(Integer stageNo) {
        if (stageNo == null || stageNo < 1 || stageNo > 7) {
            throw new BusinessException(40001, "阶段编号必须是 1 到 7");
        }
    }
}
