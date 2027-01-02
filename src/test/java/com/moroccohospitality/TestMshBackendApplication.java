package com.moroccohospitality;

import org.springframework.boot.SpringApplication;

public class TestMshBackendApplication {

	public static void main(String[] args) {
		SpringApplication.from(MshBackendApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
