package com.zeyun.admin;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication(scanBasePackages = {"com.zeyun.model", "com.zeyun.common","com.zeyun.admin"})
@MapperScan("com.zeyun.model.dao.mapper")
public class AdminMainApp {
	public static void main(String[] args) {
		SpringApplication.run(AdminMainApp.class, args);
		System.out.println("""
				  ___ ___ .__       .__      _________                        .___   _________.__                   __  .____    .__        __   \s
				 /   |   \\|__| ____ |  |__  /   _____/_____   ____   ____   __| _/  /   _____/|  |__   ____________/  |_|    |   |__| ____ |  | __
				/    ~    \\  |/ ___\\|  |  \\ \\_____  \\\\____ \\_/ __ \\_/ __ \\ / __ |   \\_____  \\ |  |  \\ /  _ \\_  __ \\   __\\    |   |  |/    \\|  |/ /
				\\    Y    /  / /_/  >   Y  \\/        \\  |_> >  ___/\\  ___// /_/ |   /        \\|   Y  (  <_> )  | \\/|  | |    |___|  |   |  \\    <\s
				 \\___|_  /|__\\___  /|___|  /_______  /   __/ \\___  >\\___  >____ |  /_______  /|___|  /\\____/|__|   |__| |_______ \\__|___|  /__|_ \\
				       \\/   /_____/      \\/        \\/|__|        \\/     \\/     \\/          \\/      \\/                           \\/       \\/     \\/
				""");
	}
}
