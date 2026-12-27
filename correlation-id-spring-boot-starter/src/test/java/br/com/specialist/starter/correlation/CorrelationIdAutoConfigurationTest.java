package br.com.specialist.starter.correlation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import jakarta.servlet.FilterChain;

public class CorrelationIdAutoConfigurationTest {
    private final WebApplicationContextRunner contextRunner = new WebApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(CorrelationIdAutoConfiguration.class));

    @Test
    void filterIsRegisteredWhenEnabledByDefault() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(CorrelationIdFilter.class);
            assertThat(context).hasSingleBean(FilterRegistrationBean.class);

            var properties = context.getBean(CorrelationIdProperties.class);
            assertThat(properties.enabled()).isTrue();
            assertThat(properties.header()).isEqualTo("X-Correlation-Id");
            assertThat(properties.mdcKey()).isEqualTo("correlationId");
        });
    }

    @Test
    void shouldNotRegisterFilterWhenDisabled() {
        contextRunner
                .withPropertyValues("processoflow.correlation.enabled=false")
                .run(context -> {
                    assertThat(context).doesNotHaveBean(CorrelationIdFilter.class);
                });
    }

    @Test
    void shouldRespectCustomHeaderAndMdcKeyProperties() {
        contextRunner
                .withPropertyValues(
                        "processoflow.correlation.header=Custom-Header",
                        "processoflow.correlation.mdc-key=customKey")
                .run(context -> {
                    var properties = context.getBean(CorrelationIdProperties.class);
                    assertThat(properties.header()).isEqualTo("Custom-Header");
                    assertThat(properties.mdcKey()).isEqualTo("customKey");
                });
    }

    @Test
    void shouldGenerateUuidPropagateMdcAndReturnHeaderWhenMissing() throws Exception {
        var properties = new CorrelationIdProperties(true, "X-Correlation-Id", "correlationId");
        var filter = new CorrelationIdFilter(properties);
        var request = new MockHttpServletRequest();
        var response = new MockHttpServletResponse();
        var mdcCapturado = new AtomicReference<String>();

        FilterChain chain = (req, res) -> mdcCapturado.set(MDC.get("correlationId"));

        filter.doFilter(request, response, chain);

        assertThat(mdcCapturado.get()).isNotBlank();
        assertThat(response.getHeader("X-Correlation-Id")).isEqualTo(mdcCapturado.get());
        assertThat(MDC.get("correlationId")).isNull();
        assertDoesNotThrow(() -> UUID.fromString(mdcCapturado.get()));
    }

    @Test
    void shouldPreserveReceivedHeaderAndClearMdcEvenInCaseOfException() throws Exception {
        var properties = new CorrelationIdProperties(true, "X-Correlation-Id", "correlationId");
        var filter = new CorrelationIdFilter(properties);
        var request = new MockHttpServletRequest();
        var response = new MockHttpServletResponse();
        var mdcCapturado = new AtomicReference<String>();
        request.addHeader("X-Correlation-Id", "req-123");

        FilterChain chain = (req, res) -> {
            mdcCapturado.set(MDC.get("correlationId"));
            throw new RuntimeException("erro simulado");
        };

        assertThrows(RuntimeException.class, () -> filter.doFilter(request, response, chain));
        assertThat(response.getHeader("X-Correlation-Id")).isEqualTo("req-123");
        assertThat(mdcCapturado.get()).isEqualTo("req-123");
        assertThat(MDC.get("correlationId")).isNull();

    }
}