package com.klef.sdp.security;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;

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

        // Allow Swagger and API documentation
        boolean isPublicEndpoint =
                path.equals("/vehicle/")
                || path.equals("/vehicle/test")
                || path.startsWith("/swagger-ui/")
                || path.startsWith("/v3/api-docs");

        if (isPublicEndpoint) {
            chain.doFilter(request, response);
            return;
        }

        String header =
                request.getHeader("Authorization");

        System.out.println(
                "Authorization Header = " + header);

        if (header == null ||
                !header.startsWith("Bearer ")) {

            sendErrorResponse(
                    response,
                    401,
                    "Authorization header is missing or invalid");
            return;
        }

        String token =
                header.substring(7).trim();

        try {

            String username =
                    jwtUtil.extractUsername(token);

            System.out.println(
                    "Username from JWT = " + username);

            if (SecurityContextHolder
                    .getContext()
                    .getAuthentication() == null) {

                String role =
                        jwtUtil.extractRole(token);

                UserDetails userDetails =
                        User.withUsername(username)
                                .password("")
                                .authorities(
                                        new SimpleGrantedAuthority(role))
                                .build();

                if (jwtUtil.validateToken(
                        token,
                        userDetails)) {

                    UsernamePasswordAuthenticationToken
                            authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities());

                    SecurityContextHolder
                            .getContext()
                            .setAuthentication(authToken);

                    System.out.println(
                            "JWT validation successful");

                    System.out.println(
                            "User Role = " + role);

                } else {

                    sendErrorResponse(
                            response,
                            401,
                            "Invalid or expired token");
                    return;
                }
            }

        } catch (Exception e) {

            System.out.println(
                    "JWT validation failed: "
                    + e.getMessage());

            sendErrorResponse(
                    response,
                    401,
                    "Invalid token");
            return;
        }

        chain.doFilter(request, response);
    }

    private void sendErrorResponse(
            HttpServletResponse response,
            int status,
            String message)
            throws IOException {

        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String jsonResponse =
                "{\"error\":\"Unauthorized\",\"message\":\""
                + message
                + "\"}";

        response.getWriter().write(jsonResponse);
    }
}