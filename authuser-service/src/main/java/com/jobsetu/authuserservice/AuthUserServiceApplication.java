package com.jobsetu.authuserservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.kafka.annotation.EnableKafka;
@SpringBootApplication(scanBasePackages = {
        "com.jobsetu.authuserservice",
        "com.jobsetu.auditcommon"
})
@EnableDiscoveryClient
@EnableKafka
@EnableFeignClients(basePackages = "com.jobsetu.authuserservice.clients")
public class AuthUserServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthUserServiceApplication.class, args);
    }

}
