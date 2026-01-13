package com.jobsetu.configserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;
import io.github.cdimascio.dotenv.Dotenv;

@SpringBootApplication
@EnableConfigServer
public class ConfigServerApplication {

    public static void main(String[] args) {
//        Dotenv dotenv = Dotenv.load();
//
//        System.setProperty("CONFIG_REPO_URL", dotenv.get("CONFIG_REPO_URL"));
//        System.setProperty("GITHUB_USERNAME", dotenv.get("GITHUB_USERNAME"));
//        System.setProperty("GITHUB_PAT", dotenv.get("GITHUB_PAT"));
        SpringApplication.run(ConfigServerApplication.class, args);
    }
}
