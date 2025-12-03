package com.unicauca.FrontManagement.infra.config;

import com.unicauca.FrontManagement.utilities.SessionData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Configuration
public class RestTemplateConfig {

    @Autowired
    private SessionData sessionData;

    @Bean
    public RestTemplate restTemplate(SessionData sessionData) {
        RestTemplate restTemplate = new RestTemplate();

        // Interceptor para agregar el token automáticamente a todas las peticiones
        restTemplate.getInterceptors().add((request, body, execution) -> {
            String token = sessionData.getAccessToken();

            if (token != null && !token.isEmpty()) {
                request.getHeaders().add("Authorization", "Bearer " + token);
            }

            return execution.execute(request, body);
        });

        return restTemplate;
    }
}
