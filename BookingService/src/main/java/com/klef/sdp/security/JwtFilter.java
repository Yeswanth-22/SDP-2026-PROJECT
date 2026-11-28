package com.klef.sdp.security;

import java.io.IOException;
import java.util.Collections;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain)
            throws ServletException, IOException {

        String path = request.getServletPath();

        // Public endpoints
        boolean isPublicEndpoint =
                path.equals("/booking/")
                || path.equals("/booking/test")
                || path.startsWith("/swagger-ui")
                || path.startsWith("/v3/api-docs");

        if (isPublicEndpoint) {

            chain.doFilter(request, response);
            return;
        }

        // Get Authorization header
        String header =
                request.getHeader("Authorization");

        System.out.println(
                "Authorization Header = " + header
        );

        // Check Authorization header
        if (header == null ||
                !header.startsWith("Bearer ")) {

            sendErrorResponse(
                    response,
                    401,
                    "Authorization header is missing or invalid"
            );

            return;
        }

        // Remove "Bearer "
        String token =
                header.substring(7).trim();

        try {

            // Validate token
            if (!jwtUtil.validateToken(token)) {

                sendErrorResponse(
                        response,
                        401,
                        "Invalid or expired token"
                );

                return;
            }

            // Get username
            String username =
                    jwtUtil.extractUsername(token);

            // Get role
            String role =
                    jwtUtil.extractRole(token);

            System.out.println(
                    "Username from JWT = " + username
            );

            System.out.println(
                    "Role from JWT = " + role
            );

            // Convert role to Spring Security format
            String authority = role;

            if (role != null &&
                    !role.startsWith("ROLE_")) {

                authority = "ROLE_" + role;
            }

            // Create authentication
            UsernamePasswordAuthenticationToken
                    authToken =
                    new UsernamePasswordAuthenticationToken(
                            username,
                            null,
                            authority != null
                                    ? Collections.singletonList(
                                            new SimpleGrantedAuthority(
                                                    authority))
                                    : Collections.emptyList()
                    );

            // Store authentication
            SecurityContextHolder
                    .getContext()
                    .setAuthentication(authToken);

            System.out.println(
                    "JWT validation successful"
            );

        } catch (Exception e) {

            System.out.println(
                    "JWT validation failed: "
                    + e.getMessage()
            );

            sendErrorResponse(
                    response,
                    401,
                    "Invalid token"
            );

            return;
        }

        // Continue request
        chain.doFilter(request, response);
    }

    private void sendErrorResponse(
            HttpServletResponse response,
            int status,
            String message)
            throws IOException {

        response.setStatus(status);

        response.setContentType(
                "application/json"
        );

        response.setCharacterEncoding(
                "UTF-8"
        );

        String jsonResponse =
                "{\"error\":\"Unauthorized\",\"message\":\""
                + message
                + "\"}";

        response.getWriter()
                .write(jsonResponse);
    }
}