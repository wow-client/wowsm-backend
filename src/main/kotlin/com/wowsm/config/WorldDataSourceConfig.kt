package com.wowsm.config

import org.springframework.boot.jdbc.DataSourceBuilder
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import javax.sql.DataSource

@Configuration
class WorldDataSourceConfig(
    private val props: AppProperties,
) {
    @Bean(name = ["worldDataSource"])
    fun worldDataSource(): DataSource = DataSourceBuilder.create()
        .url(props.acore.worldDbUrl)
        .username(props.acore.worldDbUser)
        .password(props.acore.worldDbPassword)
        .build()

    @Bean(name = ["worldJdbcTemplate"])
    fun worldJdbcTemplate(): NamedParameterJdbcTemplate =
        NamedParameterJdbcTemplate(worldDataSource())
}
