package com.ruanzhu.uav.mapper;

import com.ruanzhu.uav.entity.Drone;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface DroneMapper {
    @Select("select id, drone_id, model, status, location_lat, location_lng, battery, created_at, updated_at from drones order by id desc")
    List<Drone> findAll();

    @Select("select id, drone_id, model, status, location_lat, location_lng, battery, created_at, updated_at from drones where id = #{id} limit 1")
    Drone findById(@Param("id") Long id);

    @Select("select count(*) from drones")
    long countAll();

    @Select("select count(*) from drones where status = 'online'")
    long countOnline();

    @Insert("""
            insert into drones (drone_id, model, status, location_lat, location_lng, battery, created_at, updated_at)
            values (#{droneId}, #{model}, #{status}, #{locationLat}, #{locationLng}, #{battery}, #{createdAt}, #{updatedAt})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Drone drone);

    @Update("""
            update drones
            set drone_id = #{droneId},
                model = #{model},
                status = #{status},
                location_lat = #{locationLat},
                location_lng = #{locationLng},
                battery = #{battery},
                updated_at = #{updatedAt}
            where id = #{id}
            """)
    int update(Drone drone);

    @Delete("delete from drones where id = #{id}")
    int deleteById(@Param("id") Long id);
}
