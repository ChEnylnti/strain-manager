package com.chenylnti.strainmanager.identity;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PermissionMapper extends BaseMapper<Permission> {

    @Select("""
            SELECT *
            FROM permissions
            ORDER BY module, code
            """)
    List<Permission> selectAllPermissions();
}
