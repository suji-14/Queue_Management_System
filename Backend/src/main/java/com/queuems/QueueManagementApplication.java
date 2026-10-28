package com.queuems;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class QueueManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(QueueManagementApplication.class, args);
        System.out.println("==================================================================");
        System.out.println("  Queue Management System Backend is Running!");
        System.out.println("  REST API Base URL: http://localhost:8080/api");
        System.out.println("  Web Interface:     http://localhost:8080/index.html");
        System.out.println("==================================================================");
    }
}
