package br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class ApiVersionInterceptor implements HandlerInterceptor {

    public static final String VERSION_ATTRIBUTE = "apiVersion";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String uri = request.getRequestURI();

        if (uri.startsWith("/api/v")) {
            String version = extractVersion(uri);
            request.setAttribute(VERSION_ATTRIBUTE, version);
        }

        return true;
    }

    private String extractVersion(String uri) {
        int start = uri.indexOf("/api/v");
        int end = uri.indexOf("/", start + 7);
        if (end == -1) {
            return uri.substring(start + 5);
        }
        return uri.substring(start + 5, end);
    }
}