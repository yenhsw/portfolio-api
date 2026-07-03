package com.portfolio.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.contact")
@Getter
@Setter
public class ContactProperties {

    private int rateLimit = 5;
    private long rateWindowSeconds = 3600;
}
