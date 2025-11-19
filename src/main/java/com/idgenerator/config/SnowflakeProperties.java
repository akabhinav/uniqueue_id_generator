package com.idgenerator.config;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Configuration properties for the Snowflake ID generator.
 */
@ConfigurationProperties(prefix = "snowflake")
@Validated
public class SnowflakeProperties {

    /**
     * Datacenter ID (0-31)
     */
    @Min(0)
    @Max(31)
    private int datacenterId = 0;

    /**
     * Machine ID (0-31)
     */
    @Min(0)
    @Max(31)
    private int machineId = 0;

    public int getDatacenterId() {
        return datacenterId;
    }

    public void setDatacenterId(int datacenterId) {
        this.datacenterId = datacenterId;
    }

    public int getMachineId() {
        return machineId;
    }

    public void setMachineId(int machineId) {
        this.machineId = machineId;
    }
}
