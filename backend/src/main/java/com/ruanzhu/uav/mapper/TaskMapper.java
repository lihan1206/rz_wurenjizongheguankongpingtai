package com.ruanzhu.uav.mapper;

import com.ruanzhu.uav.entity.FlightTask;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface TaskMapper {
    @Select("""
            select id, name, drone_id, waypoints_json, altitude, start_time, end_time, status, created_at
            from flight_tasks order by id desc
            """)
    List<FlightTask> findAll();

    @Select("""
            select id, name, drone_id, waypoints_json, altitude, start_time, end_time, status, created_at
            from flight_tasks where id = #{id} limit 1
            """)
    FlightTask findById(@Param("id") Long id);

    @Select("select count(*) from flight_tasks")
    long countAll();

    @Select("select count(*) from flight_tasks where status = 'running'")
    long countRunning();

    @Insert("""
            insert into flight_tasks (name, drone_id, waypoints_json, altitude, start_time, end_time, status, created_at)
            values (#{name}, #{droneId}, #{waypointsJson}, #{altitude}, #{startTime}, #{endTime}, #{status}, #{createdAt})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(FlightTask task);

    @Update("""
            update flight_tasks
            set name = #{name},
                drone_id = #{droneId},
                waypoints_json = #{waypointsJson},
                altitude = #{altitude},
                start_time = #{startTime},
                end_time = #{endTime},
                status = #{status}
            where id = #{id}
            """)
    int update(FlightTask task);

    @Delete("delete from flight_tasks where id = #{id}")
    int deleteById(@Param("id") Long id);
}
