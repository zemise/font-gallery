package io.github.fontgallery.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;

/**
 * 统一异常处理器。
 * <p>
 * 好处：前端收到的错误结构一致，便于展示和调试。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 参数非法时返回 400。
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> handleBadRequest(IllegalArgumentException e, HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST, "BAD_REQUEST", e.getMessage(), req.getRequestURI());
    }

    /**
     * 文件不存在时返回 404。
     */
    @ExceptionHandler(java.nio.file.NoSuchFileException.class)
    public ResponseEntity<?> handleNotFound(java.nio.file.NoSuchFileException e, HttpServletRequest req) {
        return build(HttpStatus.NOT_FOUND, "NOT_FOUND", "File not found", req.getRequestURI());
    }

    /**
     * 请求参数类型错误时返回 400。
     */
    @ExceptionHandler(org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class)
    public ResponseEntity<?> handleTypeMismatch(Exception e, HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST, "BAD_REQUEST", "Invalid parameter type", req.getRequestURI());
    }

    /**
     * 兜底异常处理，避免直接把堆栈泄露给前端。
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGeneric(Exception e, HttpServletRequest req) {
        // 生产环境建议不要把 e.getMessage() 原样抛给前端（避免泄露路径等信息）
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR",
                "Unexpected error", req.getRequestURI());
    }

    /**
     * 统一构造错误响应格式。
     */
    private ResponseEntity<?> build(HttpStatus status, String code, String message, String path) {
        return ResponseEntity.status(status).contentType(MediaType.APPLICATION_JSON).body(
                Map.of(
                        "ok", false,
                        "error", Map.of(
                                "code", code,
                                "message", message == null ? "" : message,
                                "path", path,
                                "timestamp", Instant.now().toString()
                        )
                )
        );
    }
}
