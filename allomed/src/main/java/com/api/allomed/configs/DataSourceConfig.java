package com.api.allomed.configs;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.elasticsearch.repository.config.EnableElasticsearchRepositories;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(basePackages = "com.api.allomed.repository")
@EnableElasticsearchRepositories(basePackages = "com.api.allomed.repositoryElasticsearch")
public class DataSourceConfig {
    
}
