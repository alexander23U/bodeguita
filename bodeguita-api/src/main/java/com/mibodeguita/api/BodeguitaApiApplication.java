package com.mibodeguita.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la API REST del minimarket "Mi Bodeguita" (Cajamarca).
 */
@SpringBootApplication
public class BodeguitaApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(BodeguitaApiApplication.class, args);
    }
}
