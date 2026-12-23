package com.example.shopcore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ShopcoreApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShopcoreApplication.class, args);
    }
}
