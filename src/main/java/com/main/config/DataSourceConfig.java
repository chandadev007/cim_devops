package com.main.config;

import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import com.zaxxer.hikari.HikariDataSource;

@Configuration
public class DataSourceConfig {

    @Primary
    @Bean(name = "applicationDataSourceProperties")
    @ConfigurationProperties(prefix = "spring.datasource.applicationdb")
    public DataSourceProperties applicationDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Primary
    @Bean(name = "applicationDataSource")
    @ConfigurationProperties(prefix = "spring.datasource.applicationdb.hikari")
    public HikariDataSource applicationDataSource(
            @Qualifier("applicationDataSourceProperties") DataSourceProperties properties) {
        return properties.initializeDataSourceBuilder().type(HikariDataSource.class).build();
    }

    @Primary
    @Bean(name = "applicationJdbcTemplate")
    public JdbcTemplate applicationJdbcTemplate(@Qualifier("applicationDataSource") DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    @Primary
    @Bean(name = "applicationNamedParameterJdbcTemplate")
    public NamedParameterJdbcTemplate applicationNamedParameterJdbcTemplate(
            @Qualifier("applicationDataSource") DataSource dataSource) {
        return new NamedParameterJdbcTemplate(dataSource);
    }

    @Primary
    @Bean(name = "transactionManager")
    public org.springframework.transaction.PlatformTransactionManager transactionManager(
            @Qualifier("applicationDataSource") DataSource dataSource) {
        return new org.springframework.jdbc.datasource.DataSourceTransactionManager(dataSource);
    }

    @Bean(name = "collateralDataSourceProperties")
    @ConfigurationProperties(prefix = "spring.datasource.collateraldb")
    public DataSourceProperties collateralDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean(name = "collateralDataSource")
    @ConfigurationProperties(prefix = "spring.datasource.collateraldb.hikari")
    public HikariDataSource collateralDataSource(
            @Qualifier("collateralDataSourceProperties") DataSourceProperties properties) {
        return properties.initializeDataSourceBuilder().type(HikariDataSource.class).build();
    }

    @Bean(name = "collateralJdbcTemplate")
    public JdbcTemplate collateralJdbcTemplate(@Qualifier("collateralDataSource") DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    @Bean(name = "collateralNamedParameterJdbcTemplate")
    public NamedParameterJdbcTemplate collateralNamedParameterJdbcTemplate(
            @Qualifier("collateralDataSource") DataSource dataSource) {
        return new NamedParameterJdbcTemplate(dataSource);
    }
}
