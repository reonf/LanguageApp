package io.github.reonf.languageapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the backend. {@code @SpringBootApplication} turns on auto-configuration and scans this package and
 * its sub-packages for components.
 */
@SpringBootApplication
public class LanguageAppApplication {

    public static void main(String[] args) {
        SpringApplication.run(LanguageAppApplication.class, args);
    }
}
