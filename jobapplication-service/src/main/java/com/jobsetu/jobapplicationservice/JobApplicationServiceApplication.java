package com.jobsetu.jobapplicationservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = {
        "com.jobsetu.jobapplicationservice",
        "com.jobsetu.auditcommon"
})
@EnableDiscoveryClient
@EnableKafka
@EnableFeignClients
@EnableScheduling
public class JobApplicationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(JobApplicationServiceApplication.class, args);
    }

}
