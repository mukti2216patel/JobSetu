package com.jobsetu.jobpostservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.elasticsearch.autoconfigure.ElasticsearchClientAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = {
        "com.jobsetu.jobpostservice",
        "com.jobsetu.auditcommon"
}, exclude = {ElasticsearchClientAutoConfiguration.class})
@EnableDiscoveryClient
@EnableKafka
@EnableFeignClients
@EnableScheduling
public class JobPostServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(JobPostServiceApplication.class, args);
    }

}
