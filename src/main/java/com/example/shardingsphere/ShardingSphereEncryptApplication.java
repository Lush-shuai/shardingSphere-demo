package com.example.shardingsphere;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.shardingsphere.mapper")
public class ShardingSphereEncryptApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShardingSphereEncryptApplication.class, args);
    }

}