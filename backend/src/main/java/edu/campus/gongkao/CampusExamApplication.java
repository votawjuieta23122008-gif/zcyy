package edu.campus.gongkao;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
@MapperScan("edu.campus.gongkao.mapper")
public class CampusExamApplication {
    public static void main(String[] args) {
        SpringApplication.run(CampusExamApplication.class, args);
    }
}
