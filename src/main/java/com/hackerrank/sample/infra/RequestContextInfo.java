package com.hackerrank.sample.infra;

import org.jspecify.annotations.Nullable;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.context.WebApplicationContext;

import java.util.UUID;

@Component
@Scope(value = WebApplicationContext.SCOPE_REQUEST, proxyMode = ScopedProxyMode.TARGET_CLASS)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestContextInfo {
    @Nullable
    private String requestCorrelationId = null;

    public String getRequestCorrelationId() {
        if (requestCorrelationId == null) {
            requestCorrelationId = UUID.randomUUID().toString();
        }
        return requestCorrelationId;
    }
    public String setRequestCorrelationId(String traceId){
        requestCorrelationId = traceId;
        return traceId;
    }
}
