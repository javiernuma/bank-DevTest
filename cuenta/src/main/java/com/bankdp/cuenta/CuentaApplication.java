package com.bankdp.cuenta;

import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableRabbit
public class CuentaApplication {

    public static void main(String[] args) {
        SpringApplication.run(CuentaApplication.class, args);
    }

}
