package com.ruanzhu.uav.mapper;

import com.ruanzhu.uav.entity.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserMapper {
    @Select("select id, username, password, role, created_at from users where username = #{username} limit 1")
    User findByUsername(@Param("username") String username);

    @Select("select id, username, password, role, created_at from users where id = #{id} limit 1")
    User findById(@Param("id") Long id);

    @Select("select count(*) from users")
    long countAll();

    @Insert("insert into users (username, password, role, created_at) values (#{username}, #{password}, #{role}, #{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    @Select("select id, username, password, role, created_at from users order by id desc")
    List<User> findAll();
}
