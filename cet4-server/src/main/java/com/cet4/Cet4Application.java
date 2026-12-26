package com.cet4;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.cet4.mapper")
public class Cet4Application {

    public static void main(String[] args) {
        SpringApplication.run(Cet4Application.class, args);
    }
}
