package cn.oj.codebase;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan({"cn.oj.codebase.join.mapper", "cn.oj.codebase.easyrule.mapper"})
public class CodebaseApplication {

    public static void main(String[] args) {
        SpringApplication.run(CodebaseApplication.class, args);
    }

}

