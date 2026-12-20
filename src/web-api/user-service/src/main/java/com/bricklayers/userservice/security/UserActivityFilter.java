package com.bricklayers.userservice.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.bricklayers.userservice.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  UserActivityFilter
  @version  1.0.0
  @since 12.12.2026
*/
@RequiredArgsConstructor
public class UserActivityFilter extends OncePerRequestFilter {

    private final UserActivityTracker tracker;
    private final ProblemResponseWriter writer;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwtAuthentication
                && !tracker.onAuthenticatedRequest(jwtAuthentication.getToken())) {
            writer.write(request, response, ErrorCode.USER_LOCKED, ErrorCode.USER_LOCKED.detailKey());
            return;
        }
        chain.doFilter(request, response);
    }
}
