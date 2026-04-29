package com.mine.safety.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "zlmedia")
public class ZLMediaConfig {
    private String url;
    private Integer port;
    private String secret;
    private String vhost;
    private String app;

    public String getFullUrl() {
        return url + ":" + port;
    }
}
