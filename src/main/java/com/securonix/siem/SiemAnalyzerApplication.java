package com.securonix.siem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class SiemAnalyzerApplication {

    public static void main(String[] args) {
        SpringApplication.run(SiemAnalyzerApplication.class, args);
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║   Security Event Log Analyzer (Mini SIEM) Started   ║");
        System.out.println("║   Server running on: http://localhost:8080          ║");
        System.out.println("║   H2 Console: http://localhost:8080/h2-console      ║");
        System.out.println("╚══════════════════════════════════════════════════════╝");
    }
}
