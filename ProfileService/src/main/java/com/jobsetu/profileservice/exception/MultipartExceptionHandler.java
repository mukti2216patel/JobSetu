package com.jobsetu.profileservice.exception;

import org.apache.tomcat.util.http.fileupload.impl.FileCountLimitExceededException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

@ControllerAdvice
@Slf4j
public class MultipartExceptionHandler {

    @ExceptionHandler(FileCountLimitExceededException.class)
    public ResponseEntity<String> handleFileCountLimit(FileCountLimitExceededException ex, HttpServletRequest request) {
        String debug = (String) request.getAttribute("multipart.debug.exception");
        String message = "Too many file parts in the request. Please upload only the required files (businessRegistration, taxId, addressProof).";
        log.warn("Multipart parsing failed: {}. Debug attribute: {}", ex.getMessage(), debug);
        String body = message + " Details: " + ex.getMessage();
        if (debug != null) body += " | debug: " + debug;
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(MultipartException.class)
    public ResponseEntity<String> handleMultipart(MultipartException ex, HttpServletRequest request) {
        String debug = (String) request.getAttribute("multipart.debug.exception");
        String message = "Failed to parse multipart request. Ensure request is multipart/form-data and sizes are within limits.";
        log.warn("Multipart parsing failed: {}. Debug attribute: {}", ex.getMessage(), debug);
        String body = message + " Details: " + ex.getMessage();
        if (debug != null) body += " | debug: " + debug;
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<String> handleMaxSizeException(MaxUploadSizeExceededException exc, HttpServletRequest request) {
        String debug = (String) request.getAttribute("multipart.debug.exception");
        log.warn("Max upload size exceeded: {}. Debug attribute: {}", exc.getMessage(), debug);
        String body = "File too large! Please upload a smaller file.";
        if (debug != null) body += " | debug: " + debug;
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
                .body(body);
    }
}

