package com.chenylnti.strainmanager.identity;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    @Select("""
            SELECT *
            FROM users
            WHERE username = #{username}
              AND deleted_at IS NULL
            LIMIT 1
            """)
    User selectActiveByUsername(@Param("username") String username);

    @Select("""
            SELECT *
            FROM users
            WHERE deleted_at IS NULL
            ORDER BY created_at DESC
            """)
    List<User> selectActiveUsers();

    @Select("""
            SELECT DISTINCT r.code
            FROM roles r
            JOIN user_roles ur ON ur.role_id = r.id
            WHERE ur.user_id = #{userId}
            ORDER BY r.code
            """)
    List<String> selectRoleCodesByUserId(@Param("userId") String userId);

    @Select("""
            SELECT DISTINCT p.code
            FROM permissions p
            JOIN role_permissions rp ON rp.permission_id = p.id
            JOIN user_roles ur ON ur.role_id = rp.role_id
            WHERE ur.user_id = #{userId}
            ORDER BY p.code
            """)
    List<String> selectPermissionCodesByUserId(@Param("userId") String userId);
}
