package com.hazchem.supervision;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.hazchem.supervision.mapper")
@EnableAsync
@EnableScheduling
public class HazChemApplication {

    public static void main(String[] args) {
        SpringApplication.run(HazChemApplication.class, args);
    }
}
