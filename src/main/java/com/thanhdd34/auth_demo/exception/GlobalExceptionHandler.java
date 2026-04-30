package com.thanhdd34.auth_demo.exception;

import com.thanhdd34.auth_demo.dto.reponse.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    //Validation lỗi @valid
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> hanldeValidationeErrors(
            MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String field = ((FieldError) error).getField();
            String message = error.getDefaultMessage();
            errors.put(field, message);
        });

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                ErrorResponse.builder()
                        .status(HttpStatus.BAD_REQUEST.value())
                        .message("Dữ liệu không hợp lệ!")
                        .timestamp(Instant.now())
                        .errors(errors)
                        .build()
        );
    }

    //Sai username/password
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> hanldeBadCredentialsErrors(
            BadCredentialsException ex){

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                ErrorResponse.builder()
                        .status(HttpStatus.UNAUTHORIZED.value())
                        .message("Username/email hoặc password không đúng!")
                        .timestamp(Instant.now())
                        .build()
        );
    }

    //Các lỗi runtime khác
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> hanldRuntimeException(RuntimeException ex){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                ErrorResponse.builder()
                        .status(HttpStatus.BAD_REQUEST.value())
                        .message(ex.getMessage())
                        .timestamp(Instant.now())
                        .build()
        );
    }

    // bắt lỗi không mong muốn
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> hanldGenericException(Exception ex){

        log.error(">>> UNEXPECTED ERROR: ", ex);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                ErrorResponse.builder()
                        .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                        .message("Lỗi hệ thống, vui lòng thử lại sau!")
                        .timestamp(Instant.now())
                        .build()
        );
    }
}
