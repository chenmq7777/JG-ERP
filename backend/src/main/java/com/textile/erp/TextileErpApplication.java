package com.textile.erp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class TextileErpApplication {

    public static void main(String[] args) {
        SpringApplication.run(TextileErpApplication.class, args);
    }
}
