package com.ruanzhu.uav.component;

import com.ruanzhu.uav.entity.AlertLog;
import com.ruanzhu.uav.entity.Drone;
import com.ruanzhu.uav.entity.FlightLog;
import com.ruanzhu.uav.entity.FlightTask;
import com.ruanzhu.uav.entity.User;
import com.ruanzhu.uav.mapper.AlertMapper;
import com.ruanzhu.uav.mapper.DroneMapper;
import com.ruanzhu.uav.mapper.FlightLogMapper;
import com.ruanzhu.uav.mapper.TaskMapper;
import com.ruanzhu.uav.mapper.UserMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
@Order(1)
public class DataSeeder implements CommandLineRunner {
    private final UserMapper userMapper;
    private final DroneMapper droneMapper;
    private final TaskMapper taskMapper;
    private final FlightLogMapper flightLogMapper;
    private final AlertMapper alertMapper;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserMapper userMapper, DroneMapper droneMapper, TaskMapper taskMapper, FlightLogMapper flightLogMapper, AlertMapper alertMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.droneMapper = droneMapper;
        this.taskMapper = taskMapper;
        this.flightLogMapper = flightLogMapper;
        this.alertMapper = alertMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userMapper.countAll() == 0) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("123456"));
            admin.setRole("admin");
            admin.setCreatedAt(LocalDateTime.now());
            userMapper.insert(admin);

            User operator = new User();
            operator.setUsername("operator");
            operator.setPassword(passwordEncoder.encode("123456"));
            operator.setRole("operator");
            operator.setCreatedAt(LocalDateTime.now());
            userMapper.insert(operator);
        }

        if (droneMapper.countAll() == 0) {
            Drone drone1 = new Drone();
            drone1.setDroneId("DR-1001");
            drone1.setModel("巡检型 A1");
            drone1.setStatus("online");
            drone1.setLocationLat(new BigDecimal("30.274120"));
            drone1.setLocationLng(new BigDecimal("120.155070"));
            drone1.setBattery(86);
            drone1.setCreatedAt(LocalDateTime.now());
            drone1.setUpdatedAt(LocalDateTime.now());
            droneMapper.insert(drone1);

            Drone drone2 = new Drone();
            drone2.setDroneId("DR-1002");
            drone2.setModel("测绘型 B2");
            drone2.setStatus("offline");
            drone2.setLocationLat(new BigDecimal("30.274520"));
            drone2.setLocationLng(new BigDecimal("120.152070"));
            drone2.setBattery(54);
            drone2.setCreatedAt(LocalDateTime.now());
            drone2.setUpdatedAt(LocalDateTime.now());
            droneMapper.insert(drone2);

            Drone drone3 = new Drone();
            drone3.setDroneId("DR-1003");
            drone3.setModel("运输型 C3");
            drone3.setStatus("maintenance");
            drone3.setLocationLat(new BigDecimal("30.272520"));
            drone3.setLocationLng(new BigDecimal("120.159070"));
            drone3.setBattery(23);
            drone3.setCreatedAt(LocalDateTime.now());
            drone3.setUpdatedAt(LocalDateTime.now());
            droneMapper.insert(drone3);

            FlightTask task1 = new FlightTask();
            task1.setName("园区巡检");
            task1.setDroneId(drone1.getId());
            task1.setWaypointsJson("[{\"lat\":30.27412,\"lng\":120.15507},{\"lat\":30.2752,\"lng\":120.1571}]");
            task1.setAltitude(120);
            task1.setStartTime(LocalDateTime.now().minusHours(2));
            task1.setEndTime(LocalDateTime.now().minusHours(1));
            task1.setStatus("completed");
            task1.setCreatedAt(LocalDateTime.now());
            taskMapper.insert(task1);

            FlightTask task2 = new FlightTask();
            task2.setName("仓储夜巡");
            task2.setDroneId(drone1.getId());
            task2.setWaypointsJson("[{\"lat\":30.2738,\"lng\":120.1531},{\"lat\":30.2719,\"lng\":120.1542}]");
            task2.setAltitude(90);
            task2.setStartTime(LocalDateTime.now().minusMinutes(40));
            task2.setEndTime(LocalDateTime.now().plusMinutes(20));
            task2.setStatus("running");
            task2.setCreatedAt(LocalDateTime.now());
            taskMapper.insert(task2);

            FlightLog log1 = new FlightLog();
            log1.setTaskId(task1.getId());
            log1.setLat(30.27412);
            log1.setLng(120.15507);
            log1.setAltitude(118);
            log1.setTimestamp(LocalDateTime.now().minusMinutes(90));
            flightLogMapper.insert(log1);

            FlightLog log2 = new FlightLog();
            log2.setTaskId(task1.getId());
            log2.setLat(30.27481);
            log2.setLng(120.15607);
            log2.setAltitude(121);
            log2.setTimestamp(LocalDateTime.now().minusMinutes(80));
            flightLogMapper.insert(log2);

            FlightLog log3 = new FlightLog();
            log3.setTaskId(task2.getId());
            log3.setLat(30.27381);
            log3.setLng(120.15311);
            log3.setAltitude(89);
            log3.setTimestamp(LocalDateTime.now().minusMinutes(12));
            flightLogMapper.insert(log3);

            AlertLog alert1 = new AlertLog();
            alert1.setDroneId(drone2.getId());
            alert1.setType("signal_loss");
            alert1.setMessage("无人机 DR-1002 信号短暂丢失，已自动重连。");
            alert1.setTimestamp(LocalDateTime.now().minusMinutes(50));
            alert1.setStatus("unread");
            alertMapper.insert(alert1);

            AlertLog alert2 = new AlertLog();
            alert2.setDroneId(drone3.getId());
            alert2.setType("low_battery");
            alert2.setMessage("无人机 DR-1003 电量低于 15%，请尽快安排维护。");
            alert2.setTimestamp(LocalDateTime.now().minusMinutes(20));
            alert2.setStatus("read");
            alertMapper.insert(alert2);
        }
    }
}
