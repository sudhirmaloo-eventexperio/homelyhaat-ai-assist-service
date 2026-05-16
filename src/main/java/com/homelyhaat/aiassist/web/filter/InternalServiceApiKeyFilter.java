package com.homelyhaat.aiassist.web.filter;

import java.io.IOException;
import java.util.Collections;

import org.apache.commons.lang3.StringUtils;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.homelyhaat.aiassist.config.AiAssistProperties;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
@Order(0)
public class InternalServiceApiKeyFilter extends OncePerRequestFilter {

    public static final String HEADER_NAME = "X-Homelyhaat-Service-Api-Key";
    public static final String INTERNAL_ROLE = "ROLE_INTERNAL_SERVICE";

    private final AiAssistProperties aiAssistProperties;

    public InternalServiceApiKeyFilter(AiAssistProperties aiAssistProperties) {
        this.aiAssistProperties = aiAssistProperties;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path == null || !path.contains("/internal/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String expected = aiAssistProperties.getServiceApiKey();
        String provided = request.getHeader(HEADER_NAME);
        if (StringUtils.isNotBlank(expected) && expected.equals(provided)) {
            UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                    "internal-service",
                    null,
                    Collections.singletonList(new SimpleGrantedAuthority(INTERNAL_ROLE)));
            SecurityContextHolder.getContext().setAuthentication(auth);
        }
        chain.doFilter(request, response);
    }
}
