package com.woodmistri.shiprocketmock;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class ShiprocketMockApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShiprocketMockApplication.class, args);
    }

}
