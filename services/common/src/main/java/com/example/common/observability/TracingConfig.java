package com.example.common.observability;

import io.micrometer.tracing.Tracer;
import io.micrometer.tracing.annotation.NewSpan;
import io.micrometer.tracing.annotation.SpanTag;
import org.springframework.stereotype.Component;

@Component
public class TracingConfig {
    
    private final Tracer tracer;
    
    public TracingConfig(Tracer tracer) {
        this.tracer = tracer;
    }
    
    @NewSpan("custom-operation")
    public void customOperation(@SpanTag("operation.name") String operationName) {
        // Custom tracing logic
    }
    
    public void addCustomTag(String key, String value) {
        tracer.currentSpan().tag(key, value);
    }
}
