package com.enterprise.broker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class BlockTradeApplication {
    public static void main(String[] args) {
        SpringApplication.run(BlockTradeApplication.class, args);
    }
}
