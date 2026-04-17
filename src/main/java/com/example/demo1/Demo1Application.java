package com.example.demo1;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

@Slf4j
@SpringBootApplication
@EnableKafka
public class Demo1Application {

	public static void main(String[] args) {
		log.info("🚀 Starting Kafka App");
		SpringApplication.run(Demo1Application.class, args);
		log.info("✅ App started! API: http://localhost:8080");
	}

}
