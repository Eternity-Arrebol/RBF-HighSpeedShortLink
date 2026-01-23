package com.zeyun.admin;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"com.zeyun.model", "com.zeyun.common","com.zeyun.admin"})
@MapperScan("com.zeyun.model.dao.mapper")
public class AdminMainApp {
	public static void main(String[] args) {
		SpringApplication.run(AdminMainApp.class, args);
	}
}
