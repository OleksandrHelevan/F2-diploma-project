package com.bricklayers.userservice.security;

import com.bricklayers.userservice.exception.ErrorCode;
import com.bricklayers.userservice.exception.ProblemDetails;
import com.bricklayers.userservice.service.MessageService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.util.Locale;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  ProblemResponseWriter
  @version  1.0.0
  @since 12.12.2026
*/
@Component
@RequiredArgsConstructor
public class ProblemResponseWriter {

    private final JsonMapper jsonMapper;
    private final MessageService messages;

    public void write(HttpServletRequest request, HttpServletResponse response, ErrorCode errorCode,
                      String detailKey, Object... args) throws IOException {
        if (response.isCommitted()) {
            return;
        }
        Locale locale = messages.resolveLocale(request);
        String title = messages.get(locale, errorCode.titleKey());
        String detail = messages.get(locale, detailKey, args);
        response.setStatus(errorCode.status().value());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.setHeader(HttpHeaders.CONTENT_LANGUAGE, locale.toLanguageTag());
        jsonMapper.writeValue(response.getOutputStream(),
                ProblemDetails.toMap(ProblemDetails.of(errorCode, title, detail, request.getRequestURI())));
    }
}
