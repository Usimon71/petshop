package ru.udaltsov;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import ru.udaltsov.entities.gateway.Role;
import ru.udaltsov.entities.gateway.User;

@SpringBootApplication
@EntityScan(basePackages = "ru.udaltsov.entities.gateway")
public class Main {
    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }
}
