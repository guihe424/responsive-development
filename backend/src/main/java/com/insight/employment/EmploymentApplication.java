package com.insight.employment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 高校就业信息与去向分析平台 - 后端启动类
 * 为 Vue3 前端提供模拟数据 REST API
 */
@SpringBootApplication
public class EmploymentApplication {

    public static void main(String[] args) {
        SpringApplication.run(EmploymentApplication.class, args);
    }
}
