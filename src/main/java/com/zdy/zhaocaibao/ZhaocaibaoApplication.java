package com.zdy.zhaocaibao;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.zdy.zhaocaibao.mapper")
public class ZhaocaibaoApplication {

    public static void main(String[] args) {
        SpringApplication.run(ZhaocaibaoApplication.class, args);
    }

}
