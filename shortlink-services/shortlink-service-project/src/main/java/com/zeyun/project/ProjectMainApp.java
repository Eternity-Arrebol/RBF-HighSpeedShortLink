package com.zeyun.project;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.zeyun.model.dao.mapper")
public class ProjectMainApp {
	public static void main(String[] args) {
		SpringApplication.run(ProjectMainApp.class, args);
	}
}