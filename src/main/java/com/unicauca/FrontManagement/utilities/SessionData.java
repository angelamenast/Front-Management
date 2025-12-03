package com.unicauca.FrontManagement.utilities;

import org.springframework.stereotype.Component;

@Component
public class SessionData {

    private String accessToken;
    private String refreshToken;

    public void saveTokens(String access, String refresh) {
        this.accessToken = access;
        this.refreshToken = refresh;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void clear() {
        this.accessToken = null;
        this.refreshToken = null;
    }
}
