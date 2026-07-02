package com.portfolio.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.admin")
public class AdminSeedProperties {

    private boolean seedEnabled;
    private String seedEmail;
    private String seedPassword;
    private String seedName;
    private String seedAvatar;
}
