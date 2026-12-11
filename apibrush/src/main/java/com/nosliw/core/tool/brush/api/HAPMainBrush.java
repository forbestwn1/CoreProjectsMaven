package com.nosliw.core.tool.brush.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = "com.nosliw")
@ConfigurationPropertiesScan
public class HAPMainBrush {

	public static void main(String[] args) {
        SpringApplication.run(HAPMainBrush.class, args);
    }
}
