package com.ytk.project.AttendBoard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
@EnableRetry
public class AttendBoardApplication {

	public static void main(String[] args) {
		SpringApplication.run(AttendBoardApplication.class, args);
	}

}
