package com.nuclei.bff.security;

import com.nuclei.bff.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String jwt = getJwtFromRequest(request);

            if (StringUtils.hasText(jwt)) {
                log.debug("Processing JWT token for request: {} {}", request.getMethod(), request.getRequestURI());
                
                if (JwtUtil.isValidToken(jwt)) {
                    String userId = JwtUtil.getUserIdFromToken(jwt);
                    String role = JwtUtil.getRoleFromToken(jwt);
                    log.debug("JWT token valid for user ID: {} with role: {}", userId, role);
                    
                    // Create UserDetails directly from token claims (no need to call user service)
                    UserDetails userDetails = User.builder()
                            .username(userId)
                            .password("") // We don't store passwords in BFF
                            .authorities(Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role)))
                            .accountExpired(false)
                            .accountLocked(false)
                            .credentialsExpired(false)
                            .disabled(false)
                            .build();
                    
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                            userDetails, null, userDetails.getAuthorities());
                    authentication.setDetails(new org.springframework.security.web.authentication.WebAuthenticationDetailsSource().buildDetails(request));

                    SecurityContextHolder.getContext().setAuthentication(authentication);
                    log.debug("Authentication set for user ID: {} with authorities: {}", userId, userDetails.getAuthorities());
                } else {
                    log.warn("Invalid JWT token for request: {} {}", request.getMethod(), request.getRequestURI());
                }
            } else {
                log.debug("No JWT token found in request: {} {}", request.getMethod(), request.getRequestURI());
            }
        } catch (Exception ex) {
            log.error("Could not set user authentication in security context for request: {} {}", 
                     request.getMethod(), request.getRequestURI(), ex);
        }

        filterChain.doFilter(request, response);
    }

    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            String token = bearerToken.substring(7);
            log.debug("Extracted JWT token from Authorization header: {}...", 
                     token.substring(0, Math.min(20, token.length())));
            return token;
        }
        return null;
    }
}
