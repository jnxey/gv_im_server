package com.gvchat.im.domain.config;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(basePackages = "com.gvchat.im.domain.repository")
@EntityScan(basePackages = "com.gvchat.im.domain.entity")
public class DomainConfig {
}
