package com.example.treehole.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.hibernate6.Hibernate6Module;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;

@Configuration
public class JacksonConfig {

    @Bean
    public MappingJackson2HttpMessageConverter mappingJackson2HttpMessageConverter() {
        MappingJackson2HttpMessageConverter converter = new MappingJackson2HttpMessageConverter();
        ObjectMapper mapper = converter.getObjectMapper();
        
        // 注册Hibernate6Module，处理延迟加载
        Hibernate6Module module = new Hibernate6Module();
        // 配置延迟加载处理策略
        module.configure(Hibernate6Module.Feature.FORCE_LAZY_LOADING, true);
        mapper.registerModule(module);
        
        return converter;
    }
}