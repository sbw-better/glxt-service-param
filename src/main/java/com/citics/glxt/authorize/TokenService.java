package com.citics.glxt.authorize;

import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;

@Component
public class TokenService {
    private final static String ACCESS_TOKEN = "login_token";

    public LoginUser getLoginUser() {
        return getLoginUser(ServletUtils.getRequest());
    }

    public LoginUser getLoginUser(HttpServletRequest request) {
        String token = getToken(request);
        return null;
    }

    private static String getToken(HttpServletRequest request) {
        String token = ServletUtils.getRequest().getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        return token;
    }
}
