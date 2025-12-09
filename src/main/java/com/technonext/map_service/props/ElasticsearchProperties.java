package com.technonext.map_service.props;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties("spring.elasticsearch")
public class ElasticsearchProperties {
    private String uris;
    private String username;
    private String password;
    private int maxTotalConnection;
    private int maxConnectionPerRoute;
    private int connectionTimeToLive;
    private int connectTimeout;
    private int socketTimeout;
    private int connectionRequestTimeout;
    private String truststorePath;
    private String truststorePassword;
}