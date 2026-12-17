package com.wowsm.config

import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.jdbc.DataSourceBuilder
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import javax.sql.DataSource

@Configuration
class AuthDataSourceConfig {
    @Bean(name = ["authDataSource"])
    @Primary
    fun authDataSource(
        @Value("\${spring.datasource.url}") url: String,
        @Value("\${spring.datasource.username}") username: String,
        @Value("\${spring.datasource.password}") password: String,
    ): DataSource = DataSourceBuilder.create()
        .url(url)
        .username(username)
        .password(password)
        .build()

    @Bean(name = ["authJdbcTemplate"])
    @Primary
    fun authJdbcTemplate(
        @Qualifier("authDataSource") dataSource: DataSource,
    ): NamedParameterJdbcTemplate = NamedParameterJdbcTemplate(dataSource)
}
