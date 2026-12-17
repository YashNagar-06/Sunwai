package com.sunwai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

import com.sunwai.config.AppProperties;

@SpringBootApplication
@EnableConfigurationProperties(AppProperties.class)
public class SunwaiApplication {

    public static void main(String[] args) {
        SpringApplication.run(SunwaiApplication.class, args);
    }
}
