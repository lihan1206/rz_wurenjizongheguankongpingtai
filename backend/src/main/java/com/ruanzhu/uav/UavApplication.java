package com.ruanzhu.uav;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.mybatis.spring.annotation.MapperScan;

@SpringBootApplication
@ConfigurationPropertiesScan
@MapperScan("com.ruanzhu.uav.mapper")
public class UavApplication {
    public static void main(String[] args) {
        SpringApplication.run(UavApplication.class, args);
    }
}
