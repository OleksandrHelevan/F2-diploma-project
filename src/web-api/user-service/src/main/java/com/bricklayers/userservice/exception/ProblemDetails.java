package com.bricklayers.userservice.exception;

import org.springframework.http.ProblemDetail;

import java.net.URI;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  ProblemDetails
  @version  1.0.0
  @since 12.12.2026
*/
public final class ProblemDetails {

    private static final String TYPE_PREFIX = "urn:bricklayers:error:";

    private ProblemDetails() {
    }

    public static ProblemDetail of(ErrorCode errorCode, String detail, String path) {
        return of(errorCode, errorCode.title(), detail, path);
    }

    public static ProblemDetail of(ErrorCode errorCode, String title, String detail, String path) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(errorCode.status(), detail);
        problem.setTitle(title);
        return decorate(problem, errorCode, path);
    }

    public static ProblemDetail decorate(ProblemDetail problem, ErrorCode errorCode, String path) {
        problem.setType(URI.create(TYPE_PREFIX + errorCode.slug()));
        if (path != null) {
            problem.setInstance(URI.create(path));
        }
        problem.setProperty("code", errorCode.name());
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    public static Map<String, Object> toMap(ProblemDetail problem) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("type", problem.getType().toString());
        body.put("title", problem.getTitle());
        body.put("status", problem.getStatus());
        body.put("detail", problem.getDetail());
        if (problem.getInstance() != null) {
            body.put("instance", problem.getInstance().toString());
        }
        if (problem.getProperties() != null) {
            problem.getProperties().forEach((key, value) -> body.put(key, value instanceof Instant ? value.toString() : value));
        }
        return body;
    }
}
