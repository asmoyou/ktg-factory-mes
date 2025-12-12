package com.ktg.mes.pay.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.test.context.ActiveProfiles;

/**
 * 计件工资测试应用配置
 * 用于单元测试的Spring Boot主类
 * 
 * 注意：只扫描计件工资相关的包，避免加载其他模块的组件
 */
@SpringBootApplication(
    scanBasePackages = {
        "com.ktg.mes.pay", 
        "com.ktg.mes.pro.service", 
        "com.ktg.mes.pro.mapper",
        "com.ktg.mes.pro.domain",
        "com.ktg.common.core", 
        "com.ktg.common.utils",
        "com.ktg.common.annotation",
        "com.ktg.common.config",
        "com.ktg.system.service"
    },
    exclude = {
        // 排除不需要的自动配置
    }
)
@MapperScan(basePackages = {"com.ktg.mes.pay.mapper", "com.ktg.mes.pro.mapper"})
@ActiveProfiles("test")
public class PieceworkTestApplication {
    public static void main(String[] args) {
        SpringApplication.run(PieceworkTestApplication.class, args);
    }
}

