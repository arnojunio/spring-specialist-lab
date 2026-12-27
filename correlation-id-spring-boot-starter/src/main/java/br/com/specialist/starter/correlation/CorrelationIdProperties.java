package br.com.specialist.starter.correlation;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "processoflow.correlation")
public record CorrelationIdProperties(@DefaultValue("true") boolean enabled,
                @DefaultValue("X-Correlation-Id") String header,
                @DefaultValue("correlationId") String mdcKey) {
}