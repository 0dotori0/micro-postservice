package com.example.postservice.config;

import com.example.microcore.util.JsonUtil;
import com.example.postservice.component.CustomSqlSessionTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zaxxer.hikari.HikariDataSource;
import javax.sql.DataSource;
import lombok.RequiredArgsConstructor;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.annotation.MapperScan;
import org.mybatis.spring.boot.autoconfigure.SpringBootVFS;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
@MapperScan(basePackages = {"com.example.postservice.dao"})
@PropertySource(value = {
        "classpath:config/jdbc.properties", "file:${home_path}/config/jdbc.properties"
}, ignoreResourceNotFound = true)
@RequiredArgsConstructor
public class MybatisConfig {

    private final JsonUtil jsonUtil;

    private final ObjectMapper objectMapper;

    @Bean
    @ConfigurationProperties(prefix = "spring.datasource.hikari")
    public DataSource getDataSource() {

        return DataSourceBuilder.create()
                .type(HikariDataSource.class)
                .build();
    }

    @Bean
    public SqlSessionFactory sqlSessionFactory(DataSource dataSource,
            ApplicationContext applicationContext) throws Exception {
        SqlSessionFactoryBean factoryBean = new SqlSessionFactoryBean();
        factoryBean.setDataSource(dataSource);
        factoryBean.setConfigLocation(applicationContext.getResource("classpath:/mybatis-config.xml"));
        factoryBean.setMapperLocations(applicationContext.getResources("classpath:/mapper/*/*.xml"));
        factoryBean.setTypeAliasesPackage("com.example.postservice,com.example.microcore.model");
        factoryBean.setVfs(SpringBootVFS.class);

        return factoryBean.getObject();
    }

    @Primary
    @Bean
    public SqlSession sqlSession(SqlSessionFactory sqlSessionFactory) {

        return new CustomSqlSessionTemplate(sqlSessionFactory, jsonUtil, objectMapper);
    }

    @Bean
    public PlatformTransactionManager transactionManager(DataSource dataSource) {

        return new DataSourceTransactionManager(dataSource);
    }
}
