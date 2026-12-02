package com.yastikalti.core;

import com.yastikalti.core.audit.ActorProvider;
import com.yastikalti.core.audit.AuditLogger;
import com.yastikalti.core.autoconfigure.YastikaltiCoreAutoConfiguration;
import com.yastikalti.core.client.CorrelationIdInterceptor;
import com.yastikalti.core.event.DomainEventPublisher;
import com.yastikalti.core.logging.LoggingAspect;
import com.yastikalti.core.web.advice.GlobalExceptionHandler;
import com.yastikalti.core.web.advice.JpaExceptionHandler;
import com.yastikalti.core.web.filter.CorrelationIdFilter;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.web.client.RestClientCustomizer;
import org.springframework.boot.web.client.RestTemplateCustomizer;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;

import static org.assertj.core.api.Assertions.assertThat;

class YastikaltiCoreApplicationTests {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(YastikaltiCoreAutoConfiguration.class));

    @Test
    void autoConfigurationRegistersCoreBeans() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(CorrelationIdFilter.class);
            assertThat(context).hasSingleBean(GlobalExceptionHandler.class);
            assertThat(context).hasSingleBean(JpaExceptionHandler.class);
            assertThat(context).hasSingleBean(LoggingAspect.class);
            assertThat(context).hasSingleBean(ActorProvider.class);
            assertThat(context).hasSingleBean(AuditLogger.class);
            assertThat(context).hasSingleBean(DomainEventPublisher.class);
            assertThat(context).hasSingleBean(CorrelationIdInterceptor.class);
            assertThat(context).hasSingleBean(RestClientCustomizer.class);
            assertThat(context).hasSingleBean(RestTemplateCustomizer.class);
        });
    }

    @Test
    void auditLoggerDisabledWhenPropertyIsFalse() {
        contextRunner
                .withPropertyValues("yastikalti.core.audit-enabled=false")
                .run(context -> assertThat(context).doesNotHaveBean(AuditLogger.class));
    }

    @Test
    void customizersAddCorrelationIdInterceptorWithoutDuplicates() {
        contextRunner.run(context -> {
            RestTemplateCustomizer restTemplateCustomizer = context.getBean(RestTemplateCustomizer.class);
            RestTemplate restTemplate = new RestTemplate();
            restTemplateCustomizer.customize(restTemplate);
            restTemplateCustomizer.customize(restTemplate);
            assertThat(restTemplate.getInterceptors())
                    .filteredOn(CorrelationIdInterceptor.class::isInstance)
                    .hasSize(1);

            RestClientCustomizer restClientCustomizer = context.getBean(RestClientCustomizer.class);
            RestClient.Builder builder = RestClient.builder();
            restClientCustomizer.customize(builder);
            restClientCustomizer.customize(builder);
            builder.requestInterceptors(interceptors -> assertThat(interceptors)
                    .filteredOn(CorrelationIdInterceptor.class::isInstance)
                    .hasSize(1));
        });
    }
}
