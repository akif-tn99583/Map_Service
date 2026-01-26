package com.technonext.map_service.config;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import co.elastic.clients.transport.ElasticsearchTransport;
import co.elastic.clients.transport.rest_client.RestClientTransport;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.map_service.exception.ElasticsearchOperationException;
import com.technonext.map_service.props.ElasticsearchProperties;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpHost;
import org.apache.http.HttpResponseInterceptor;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.ssl.SSLContexts;
import org.elasticsearch.client.RestClient;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchClients;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.repository.config.EnableElasticsearchRepositories;

import javax.net.ssl.SSLContext;
import java.io.File;
import java.security.KeyStore;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

@Configuration
@EnableConfigurationProperties
@RequiredArgsConstructor
@EnableElasticsearchRepositories(
        basePackages = {"com.technonext.map_service.repository.elastic"}
)
public class ElasticSearchConfig {
    private final ElasticsearchProperties elasticsearchProperties;

    @Bean
    public SSLContext elasticsearchSslContext() {
        try {
            if (StringUtils.isNotBlank(elasticsearchProperties.getTruststorePath())) {
                // Use custom truststore (internal/self-signed)
                return SSLContexts.custom()
                        .loadTrustMaterial(
                                new File(elasticsearchProperties.getTruststorePath()),
                                elasticsearchProperties.getTruststorePassword().toCharArray())
                        .build();
            } else {
                // Use JVM default truststore (public CA)
                return SSLContexts.custom()
                        .loadTrustMaterial((KeyStore) null, null) // uses JVM default
                        .build();
            }
        } catch (Exception e) {
            throw new ElasticsearchOperationException("Failed to initialize SSLContext for Elasticsearch", e);
        }
    }

    @Bean
    public RestClient restClient(SSLContext sslContext) {
        try {
            BasicCredentialsProvider credentialsProvider = new BasicCredentialsProvider();
            credentialsProvider.setCredentials(AuthScope.ANY,
                    new UsernamePasswordCredentials(elasticsearchProperties.getUsername(), elasticsearchProperties.getPassword())
            );

            return RestClient.builder(getHttpHosts())
                    .setHttpClientConfigCallback(httpClientBuilder ->
                            httpClientBuilder
                                    .setDefaultCredentialsProvider(credentialsProvider)
                                    .setSSLContext(sslContext) // secure HTTPS
                                    .addInterceptorLast((HttpResponseInterceptor) (response, context) ->
                                            response.addHeader("X-Elastic-Product", "Elasticsearch"))
                                    .setMaxConnTotal(elasticsearchProperties.getMaxTotalConnection())
                                    .setMaxConnPerRoute(elasticsearchProperties.getMaxConnectionPerRoute())
                                    .setConnectionTimeToLive(elasticsearchProperties.getConnectionTimeToLive(), TimeUnit.SECONDS)
                    )
                    .setRequestConfigCallback(requestConfigBuilder ->
                            requestConfigBuilder
                                    .setConnectTimeout(elasticsearchProperties.getConnectTimeout())
                                    .setSocketTimeout(elasticsearchProperties.getSocketTimeout())
                                    .setConnectionRequestTimeout(elasticsearchProperties.getConnectionRequestTimeout())
                    )
                    .build();
        } catch (Exception e) {
            throw new ElasticsearchOperationException("Failed to initialize RestClient for Elasticsearch", e);
        }
    }

    @Bean
    public ElasticsearchClient elasticsearchClient(RestClient restClient,  @org.springframework.beans.factory.annotation.Qualifier("camelCaseObjectMapper") ObjectMapper objectMapper) {
        JacksonJsonpMapper jsonMapper = new JacksonJsonpMapper(objectMapper);
        ElasticsearchTransport transport = new RestClientTransport(restClient, jsonMapper);
        return new ElasticsearchClient(transport);
    }

    @Bean
    public ElasticsearchOperations elasticsearchTemplate(ElasticsearchClient elasticsearchClient) {
        return new ElasticsearchTemplate(elasticsearchClient);
    }

    private HttpHost[] getHttpHosts() {
        return Arrays.stream(elasticsearchProperties.getUris().split(","))
                .map(x -> HttpHost.create(x.trim()))
                .toArray(HttpHost[]::new);
    }
}
