package com.rental.system;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.rental.system.mapper")
public class VehicleRentalApplication {
    public static void main(String[] args) {
        SpringApplication.run(VehicleRentalApplication.class, args);
    }
}
