package hr.algebra.recipemealplanning.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

/**
 * Outbound HTTP clients configured with explicit connection and read timeouts.
 */
@Configuration
public class OutboundClientsConfiguration {

    /** LiteLLM pool bridge: reasoning models answer slowly. */
    @Bean
    RestClient aiRestClient() {
        return client(Duration.ofSeconds(5), Duration.ofSeconds(60));
    }

    private static RestClient client(Duration connect, Duration read) {
        JdkClientHttpRequestFactory factory =
                new JdkClientHttpRequestFactory(HttpClient.newBuilder().connectTimeout(connect).build());
        factory.setReadTimeout(read);
        return RestClient.builder().requestFactory(factory).build();
    }
}
