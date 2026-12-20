package com.bricklayers.userservice.security;

import com.bricklayers.userservice.exception.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  ProblemAccessDeniedHandler
  @version  1.0.0
  @since 12.12.2026
*/
@Component
@RequiredArgsConstructor
public class ProblemAccessDeniedHandler implements AccessDeniedHandler {

    private final ProblemResponseWriter writer;

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException e)
            throws IOException {
        writer.write(request, response, ErrorCode.ACCESS_DENIED, ErrorCode.ACCESS_DENIED.detailKey());
    }
}
