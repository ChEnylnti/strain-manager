package com.chenylnti.strainmanager.backup;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface BackupRecordMapper extends BaseMapper<BackupRecord> {

    @Select("""
            SELECT *
            FROM backup_records
            WHERE status = 'success'
            ORDER BY created_at DESC
            LIMIT 1
            """)
    BackupRecord selectLatestSuccess();
}
