package com.ruanzhu.uav.mapper;

import com.ruanzhu.uav.entity.FlightLog;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface FlightLogMapper {
    @Select("""
            select id, task_id, lat, lng, altitude, timestamp
            from flight_logs
            order by timestamp desc, id desc
            """)
    List<FlightLog> findAll();

    @Select("""
            select id, task_id, lat, lng, altitude, timestamp
            from flight_logs
            where task_id = #{taskId}
            order by timestamp desc, id desc
            """)
    List<FlightLog> findByTaskId(@Param("taskId") Long taskId);

    @Select("select count(*) from flight_logs")
    long countAll();

    @Insert("""
            insert into flight_logs (task_id, lat, lng, altitude, timestamp)
            values (#{taskId}, #{lat}, #{lng}, #{altitude}, #{timestamp})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(FlightLog log);
}
