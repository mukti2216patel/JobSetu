package com.jobsetu.profileservice.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.multipart.MultipartResolver;

import java.io.IOException;
import java.util.Map;

@Slf4j
@Component
public class MultipartDebugFilter extends OncePerRequestFilter {

    @Autowired
    private MultipartResolver multipartResolver;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String uri = request.getRequestURI();
        String method = request.getMethod();
        String contentType = request.getContentType();
        int contentLength = request.getContentLength();

        log.info("[MultipartDebug] Incoming request {} {} Content-Type='{}' Content-Length='{}'",
                method, uri, contentType, contentLength);

        if (multipartResolver.isMultipart(request)) {
            try {
                MultipartHttpServletRequest multiReq = multipartResolver.resolveMultipart(request);
                Map<String, MultipartFile> fileMap = multiReq.getFileMap();

                long totalSize = fileMap.values().stream().mapToLong(MultipartFile::getSize).sum();
                log.info("[MultipartDebug] Found {} file parts with total size={} bytes",
                        fileMap.size(), totalSize);

                fileMap.forEach((name, file) ->
                        log.info("[MultipartDebug] Part name='{}' size={} bytes", name, file.getSize()));
            } catch (Exception ex) {
                log.error("[MultipartDebug] Exception when parsing multipart request: {}: {}",
                        ex.getClass().getName(), ex.getMessage());
                request.setAttribute("multipart.debug.exception",
                        ex.getClass().getName() + ": " + ex.getMessage());
            }
        }

        filterChain.doFilter(request, response);
    }
}
