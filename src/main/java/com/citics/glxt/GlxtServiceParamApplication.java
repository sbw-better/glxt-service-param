package com.citics.glxt;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = "com.citics.glxt.*")
@MapperScan("com.citics.glxt.*.mapper")
public class GlxtServiceParamApplication {

    public static void main(String[] args) {
        SpringApplication.run(GlxtServiceParamApplication.class, args);
    }
}
