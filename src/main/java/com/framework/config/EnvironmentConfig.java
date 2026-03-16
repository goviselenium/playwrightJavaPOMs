package com.framework.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * Maps to src/main/resources/config/{env}.json
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class EnvironmentConfig {
    private String environment;
    private String baseUrl;
    private String username;
    private String password;
    private int defaultTimeout;
    private int navigationTimeout;
    private String apiBaseUrl;
    private DbConfig db;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DbConfig {
        private String host;
        private int port;
        private String name;
    }
}
