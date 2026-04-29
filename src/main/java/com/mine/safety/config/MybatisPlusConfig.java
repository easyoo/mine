package com.mine.safety.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@MapperScan("com.mine.safety.mapper")
public class MybatisPlusConfig {
}
