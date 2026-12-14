package com.dadok.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

/**
 * 모든 컨트롤러에서 던진 예외를 여기서 한 번에 받아서 같은 모양의 JSON 으로 돌려준다.
 * { "status": 400, "message": "한 줄 평을 적어 주세요.", "timestamp": "..." }
 * 프론트는 message 를 그대로 화면에 보여주면 된다.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    public record ErrorResponse(int status, String message, LocalDateTime timestamp) {
        static ResponseEntity<ErrorResponse> of(HttpStatus status, String message) {
            return ResponseEntity.status(status).body(new ErrorResponse(status.value(), message, LocalDateTime.now()));
        }
    }

    // 서비스에서 상태 코드를 정해서 던진 예외 (404, 409 등)
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> handleStatus(ResponseStatusException e) {
        HttpStatus status = HttpStatus.valueOf(e.getStatusCode().value());
        String message = e.getReason() != null ? e.getReason() : status.getReasonPhrase();
        return ErrorResponse.of(status, message);
    }

    // 잘못된 입력값 → 400 (예전에는 500 으로 나갔다)
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException e) {
        return ErrorResponse.of(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    // JSON 모양이 틀렸거나, 필수 파라미터가 없거나, 숫자 자리에 글자가 온 경우 → 400
    @ExceptionHandler({HttpMessageNotReadableException.class, MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErrorResponse> handleBadRequest(Exception e) {
        return ErrorResponse.of(HttpStatus.BAD_REQUEST, "요청 형식이 올바르지 않아요.");
    }

    // 없는 주소(404), 지원하지 않는 메서드(405) 등 스프링이 이미 상태 코드를 알고 있는 예외는 그 코드 그대로
    @ExceptionHandler({ErrorResponseException.class, HttpRequestMethodNotSupportedException.class,
            NoResourceFoundException.class})
    public ResponseEntity<ErrorResponse> handleSpringError(Exception e) {
        HttpStatus status = HttpStatus.valueOf(((org.springframework.web.ErrorResponse) e).getStatusCode().value());
        return ErrorResponse.of(status, status == HttpStatus.NOT_FOUND ? "없는 주소예요." : status.getReasonPhrase());
    }

    // 그 밖의 예상하지 못한 에러 → 500. 자세한 내용은 서버 로그에만 남기고 사용자에게는 숨긴다
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnknown(Exception e) {
        log.error("처리하지 못한 예외", e);
        return ErrorResponse.of(HttpStatus.INTERNAL_SERVER_ERROR, "서버에 문제가 생겼어요. 잠시 후 다시 시도해 주세요.");
    }
}
