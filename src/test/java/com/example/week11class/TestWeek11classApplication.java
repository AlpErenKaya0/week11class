package com.example.week11class;

import org.springframework.boot.SpringApplication;

public class TestWeek11classApplication {

	public static void main(String[] args) {
		SpringApplication.from(Week11classApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
