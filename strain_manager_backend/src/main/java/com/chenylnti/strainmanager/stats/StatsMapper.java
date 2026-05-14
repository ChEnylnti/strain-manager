package com.chenylnti.strainmanager.stats;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface StatsMapper {

    @Select("SELECT COUNT(*) FROM projects WHERE deleted_at IS NULL")
    long countProjects();

    @Select("SELECT COUNT(*) FROM projects WHERE deleted_at IS NULL AND status = #{status}")
    long countProjectsByStatus(String status);

    @Select("SELECT COUNT(*) FROM project_stage_records")
    long countStageRecords();

    @Select("SELECT COUNT(*) FROM storage_boxes WHERE deleted_at IS NULL")
    long countStorageBoxes();

    @Select("SELECT COUNT(*) FROM storage_box_wells")
    long countOccupiedWells();

    @Select("""
            SELECT status, COUNT(*) AS count
            FROM projects
            WHERE deleted_at IS NULL
            GROUP BY status
            ORDER BY status
            """)
    List<StatusCountVO> countProjectsGroupByStatus();

    @Select("""
            SELECT current_stage AS stage_no, COUNT(*) AS count
            FROM projects
            WHERE deleted_at IS NULL
            GROUP BY current_stage
            ORDER BY current_stage
            """)
    List<StageCountVO> countProjectsGroupByStage();
}
