package com.hackerrank.sample.infra;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TraceIdFilter extends OncePerRequestFilter {

    public static final String TRACE_ID_HEADER = "X-Trace-Id";
    public static final String TRACE_ID_LOG_PROP = "requestId";

    private final RequestContextInfo requestContextInfo;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String traceId = request.getHeader(TRACE_ID_HEADER);

        if (traceId == null || traceId.isBlank()) {
            traceId = requestContextInfo.getRequestCorrelationId();
        } else {
            requestContextInfo.setRequestCorrelationId(traceId);
        }
        response.setHeader(TRACE_ID_HEADER, traceId);
        MDC.put(TRACE_ID_LOG_PROP, traceId);
        filterChain.doFilter(request, response);
    }
}