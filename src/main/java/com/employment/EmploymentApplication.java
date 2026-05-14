package com.employment;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 待就业人员信息管理系统启动类
 *
 * @author employment
 */
@SpringBootApplication
@MapperScan("com.employment.mapper")
public class EmploymentApplication {

    public static void main(String[] args) {
        SpringApplication.run(EmploymentApplication.class, args);
        System.out.println("=== 待就业人员信息管理系统启动成功 ===");
    }
}
