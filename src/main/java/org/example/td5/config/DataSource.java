package org.example.td5.config;

import org.springframework.context.annotation.Bean;

public class DataSource {
    private final String url;
    private final String username;
    private final String password;

    public DataSource(String url, String username, String password) {
        this.url = url;
        this.username = username;
        this.password = password;
    }
    @Bean
    public String getUrl() {
        return url;
    }