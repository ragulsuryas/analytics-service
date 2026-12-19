package com.urlshortener.analytics.config;

import com.urlshortener.analytics.constant.StatsConstants;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

// The stats API is for other services only. They prove who they are with a shared key.
// Users reach stats through link-service, which checks they own the link first.
@Component
public class InternalKeyInterceptor implements HandlerInterceptor {

    private final byte[] expectedKey;

    public InternalKeyInterceptor(@Value("${app.internal-key}") String expectedKey) {
        this.expectedKey = expectedKey.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String sentKey = request.getHeader(StatsConstants.INTERNAL_KEY_HEADER);
        if (sentKey != null && expectedKey.length > 0 && matches(sentKey)) {
            return true;
        }
        reject(response);
        return false;
    }

    // Compares in constant time, so the time taken does not leak how much of the key was right
    private boolean matches(String sentKey) {
        return MessageDigest.isEqual(expectedKey, sentKey.getBytes(StandardCharsets.UTF_8));
    }

    private void reject(HttpServletResponse response) throws Exception {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.getWriter().write("{\"title\":\"Unauthorized\",\"status\":401,\"detail\":\"A valid internal key is required\"}");
    }
}
