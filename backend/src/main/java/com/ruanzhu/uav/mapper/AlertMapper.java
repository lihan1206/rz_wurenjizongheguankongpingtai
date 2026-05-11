package com.ruanzhu.uav.mapper;

import com.ruanzhu.uav.entity.AlertLog;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface AlertMapper {
    @Select("""
            select id, drone_id, type, message, timestamp, status
            from alert_logs
            order by timestamp desc, id desc
            """)
    List<AlertLog> findAll();

    @Select("select count(*) from alert_logs")
    long countAll();

    @Select("select count(*) from alert_logs where status = 'unread'")
    long countUnread();

    @Insert("""
            insert into alert_logs (drone_id, type, message, timestamp, status)
            values (#{droneId}, #{type}, #{message}, #{timestamp}, #{status})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AlertLog alertLog);

    @Update("update alert_logs set status = 'read' where id = #{id}")
    int markAsRead(@Param("id") Long id);

    @Delete("delete from alert_logs where id = #{id}")
    int deleteById(@Param("id") Long id);
}
