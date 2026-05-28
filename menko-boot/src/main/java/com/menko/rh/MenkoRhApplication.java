package com.menko.rh;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication(scanBasePackages = "com.menko.rh")
@EnableAsync
public class MenkoRhApplication {

    public static void main(String[] args) {
        SpringApplication.run(MenkoRhApplication.class, args);
    }
}
