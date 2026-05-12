package com.lab.equipment;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.lab.equipment.mapper")
public class LabEquipmentApplication {
    public static void main(String[] args) {
        SpringApplication.run(LabEquipmentApplication.class, args);
    }
}
