package com.unicauca.FrontManagement.services;

import com.unicauca.FrontManagement.utilities.SessionData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.function.Supplier;

@Service
public class AuthService {

    @Autowired
    private SessionData sessionData;

    @Autowired
    private RestTemplate restTemplate;

    private final String TOKEN_URL =
            "http://localhost:8080/realms/proyecto_gestion/protocol/openid-connect/token";

    // ----------------------------
    // LOGIN NORMAL
    // ----------------------------
    public void loginAndSaveTokens(String email, String password) {

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "password");
        form.add("client_id", "proyecto_gestion-desktop");
        form.add("client_secret", "NQ1OzvYYl87TPihC91ey6EuYkccDWTtd");
        form.add("username", email);
        form.add("password", password);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(form, headers);

        ResponseEntity<Map> response =
                restTemplate.postForEntity(TOKEN_URL, request, Map.class);

        String access = (String) response.getBody().get("access_token");
        String refresh = (String) response.getBody().get("refresh_token");

        sessionData.saveTokens(access, refresh);
    }

    // ----------------------------
    // REFRESCAR TOKEN
    // ----------------------------
    public boolean refreshToken() {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("grant_type", "refresh_token");
            form.add("client_id", "proyecto_gestion-desktop");
            form.add("client_secret", "NQ1OzvYYl87TPihC91ey6EuYkccDWTtd");
            form.add("refresh_token", sessionData.getRefreshToken());

            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(form, headers);

            ResponseEntity<Map> response =
                    restTemplate.postForEntity(TOKEN_URL, request, Map.class);

            String newAccess = (String) response.getBody().get("access_token");
            String newRefresh = (String) response.getBody().get("refresh_token");

            sessionData.saveTokens(newAccess, newRefresh);

            return true;

        } catch (Exception e) {
            System.out.println("No se pudo refrescar el token: " + e.getMessage());
            return false;
        }
    }

    // ----------------------------
    // ENVOLTORIO PARA REINTENTAR AUTOMÁTICAMENTE
    // ----------------------------
    public <T> T secureRequest(Supplier<T> requestFunc) {

        try {
            return requestFunc.get();
        } catch (HttpClientErrorException ex) {

            // Si Keycloak dice "token expired"
            if (ex.getStatusCode() == HttpStatus.UNAUTHORIZED) {

                if (refreshToken()) {
                    // Reintentamos con token nuevo
                    return requestFunc.get();
                }
            }

            throw ex;
        }
    }
}
