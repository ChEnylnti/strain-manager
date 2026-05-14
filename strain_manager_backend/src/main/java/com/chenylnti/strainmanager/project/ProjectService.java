package com.chenylnti.strainmanager.project;

import com.chenylnti.strainmanager.common.PageResponse;

public interface ProjectService {

    PageResponse<ProjectVO> page(ProjectQueryRequest request);

    ProjectVO get(String id);

    ProjectVO create(CreateProjectRequest request);

    ProjectVO update(String id, UpdateProjectRequest request);

    void delete(String id);

    ProjectVO updateStage(String id, UpdateProjectStageRequest request);

    ProjectVO updateStatus(String id, UpdateProjectStatusRequest request);
}
