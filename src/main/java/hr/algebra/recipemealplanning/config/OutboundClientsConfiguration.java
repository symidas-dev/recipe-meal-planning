package hr.algebra.recipemealplanning.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

/**
 * One client per outbound dependency: the AI route legitimately needs 60 s while a catalog
 * lookup must fail in seconds, so a single global timeout cannot serve both.
 */
@Configuration
public class OutboundClientsConfiguration {

    /** Open Food Facts: keyless nutrition lookup, must fail fast. */
    @Bean
    RestClient catalogRestClient() {
        return client(Duration.ofSeconds(3), Duration.ofSeconds(6));
    }

    /** TheMealDB: catalog import, tolerant of a slow public API. */
    @Bean
    RestClient importRestClient() {
        return client(Duration.ofSeconds(5), Duration.ofSeconds(15));
    }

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
