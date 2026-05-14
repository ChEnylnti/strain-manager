package com.chenylnti.strainmanager.project;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chenylnti.strainmanager.common.BusinessException;
import com.chenylnti.strainmanager.common.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProjectServiceImpl implements ProjectService {

    private final ProjectMapper projectMapper;

    @Override
    public PageResponse<ProjectVO> page(ProjectQueryRequest request) {
        var wrapper = new LambdaQueryWrapper<Project>()
                .isNull(Project::getDeletedAt)
                .eq(request.status() != null, Project::getStatus, request.status())
                .eq(request.currentStage() != null, Project::getCurrentStage, request.currentStage())
                .like(request.keyword() != null && !request.keyword().isBlank(), Project::getName, request.keyword())
                .orderByDesc(Project::getUpdatedAt);

        var page = projectMapper.selectPage(new Page<>(request.safePage(), request.safeSize()), wrapper);
        var items = page.getRecords().stream().map(ProjectVO::from).toList();

        return new PageResponse<>(items, page.getCurrent(), page.getSize(), page.getTotal());
    }

    @Override
    public ProjectVO get(String id) {
        return ProjectVO.from(requireProject(id));
    }

    @Override
    @Transactional
    public ProjectVO create(CreateProjectRequest request) {
        var now = OffsetDateTime.now();
        var project = new Project();
        project.setId(UUID.randomUUID().toString());
        project.setName(request.name());
        project.setCurrentStage(request.currentStage() == null ? 1 : request.currentStage());
        project.setStatus(request.status() == null ? ProjectStatus.active : request.status());
        project.setOwnerUserId(request.ownerUserId());
        project.setPriority(request.priority() == null ? 0 : request.priority());
        project.setRemark(request.remark());
        project.setCreatedAt(now);
        project.setUpdatedAt(now);

        projectMapper.insert(project);
        return ProjectVO.from(project);
    }

    @Override
    @Transactional
    public ProjectVO update(String id, UpdateProjectRequest request) {
        var project = requireProject(id);
        project.setName(request.name());
        project.setOwnerUserId(request.ownerUserId());
        project.setPriority(request.priority() == null ? 0 : request.priority());
        project.setRemark(request.remark());
        project.setUpdatedAt(OffsetDateTime.now());

        projectMapper.updateById(project);
        return ProjectVO.from(project);
    }

    @Override
    @Transactional
    public void delete(String id) {
        var project = requireProject(id);
        project.setDeletedAt(OffsetDateTime.now());
        project.setUpdatedAt(OffsetDateTime.now());
        projectMapper.updateById(project);
    }

    @Override
    @Transactional
    public ProjectVO updateStage(String id, UpdateProjectStageRequest request) {
        var project = requireProject(id);

        if (project.getStatus() == ProjectStatus.archived) {
            throw new BusinessException(40901, "已归档项目不能移动阶段");
        }

        project.setCurrentStage(request.currentStage());
        project.setUpdatedAt(OffsetDateTime.now());
        projectMapper.updateById(project);

        return ProjectVO.from(project);
    }

    @Override
    @Transactional
    public ProjectVO updateStatus(String id, UpdateProjectStatusRequest request) {
        var project = requireProject(id);
        var now = OffsetDateTime.now();
        project.setStatus(request.status());
        project.setUpdatedAt(now);

        if (request.status() == ProjectStatus.completed) {
            project.setCompletedAt(now);
        }

        if (request.status() == ProjectStatus.archived) {
            project.setArchivedAt(now);
        }

        projectMapper.updateById(project);
        return ProjectVO.from(project);
    }

    private Project requireProject(String id) {
        var project = projectMapper.selectById(id);

        if (project == null || project.getDeletedAt() != null) {
            throw new BusinessException(40401, "项目不存在");
        }

        return project;
    }
}
