package com.idgenerator.config;

import com.idgenerator.generator.SnowflakeIdGenerator;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class for Snowflake ID generator beans.
 */
@Configuration
@EnableConfigurationProperties(SnowflakeProperties.class)
public class SnowflakeConfig {

    /**
     * Creates the Snowflake ID generator bean.
     *
     * @param properties Configuration properties
     * @return Configured SnowflakeIdGenerator instance
     */
    @Bean
    public SnowflakeIdGenerator snowflakeIdGenerator(SnowflakeProperties properties) {
        return new SnowflakeIdGenerator(
            properties.getDatacenterId(),
            properties.getMachineId()
        );
    }
}
