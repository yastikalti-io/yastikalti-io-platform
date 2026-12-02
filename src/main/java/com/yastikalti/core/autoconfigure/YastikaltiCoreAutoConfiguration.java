package com.yastikalti.core.autoconfigure;

import com.yastikalti.core.audit.ActorProvider;
import com.yastikalti.core.audit.AuditLogger;
import com.yastikalti.core.client.CorrelationIdInterceptor;
import com.yastikalti.core.event.DomainEventPublisher;
import com.yastikalti.core.logging.LoggingAspect;
import com.yastikalti.core.web.advice.GlobalExceptionHandler;
import com.yastikalti.core.web.advice.JpaExceptionHandler;
import com.yastikalti.core.web.filter.CorrelationIdFilter;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.client.RestClientCustomizer;
import org.springframework.boot.web.client.RestTemplateCustomizer;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;

@AutoConfiguration
@EnableConfigurationProperties(YastikaltiCoreProperties.class)
public class YastikaltiCoreAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public CorrelationIdFilter correlationIdFilter(YastikaltiCoreProperties properties) {
        return new CorrelationIdFilter(properties);
    }

    @Bean
    @ConditionalOnMissingBean
    public GlobalExceptionHandler globalExceptionHandler(YastikaltiCoreProperties properties) {
        return new GlobalExceptionHandler(properties);
    }

    @Bean
    @ConditionalOnMissingBean
    public LoggingAspect loggingAspect() {
        return new LoggingAspect();
    }

    @Bean
    @ConditionalOnMissingBean
    public ActorProvider actorProvider() {
        return () -> "SYSTEM";
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "yastikalti.core", name = "audit-enabled", havingValue = "true", matchIfMissing = true)
    public AuditLogger auditLogger(ActorProvider actorProvider) {
        return new AuditLogger(actorProvider);
    }

    @Bean
    @ConditionalOnMissingBean
    public DomainEventPublisher domainEventPublisher(ApplicationEventPublisher publisher) {
        return new DomainEventPublisher(publisher);
    }

    @Bean
    @ConditionalOnMissingBean
    public CorrelationIdInterceptor correlationIdInterceptor(YastikaltiCoreProperties properties) {
        return new CorrelationIdInterceptor(properties);
    }

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass({RestClient.class, RestClientCustomizer.class})
    static class RestClientCorrelationConfiguration {

        @Bean
        @ConditionalOnMissingBean(name = "correlationIdRestClientCustomizer")
        public RestClientCustomizer correlationIdRestClientCustomizer(CorrelationIdInterceptor interceptor) {
            return builder -> builder.requestInterceptors(interceptors -> {
                if (interceptors.stream().noneMatch(CorrelationIdInterceptor.class::isInstance)) {
                    interceptors.add(interceptor);
                }
            });
        }
    }

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass({RestTemplate.class, RestTemplateCustomizer.class})
    static class RestTemplateCorrelationConfiguration {

        @Bean
        @ConditionalOnMissingBean(name = "correlationIdRestTemplateCustomizer")
        public RestTemplateCustomizer correlationIdRestTemplateCustomizer(CorrelationIdInterceptor interceptor) {
            return restTemplate -> {
                List<ClientHttpRequestInterceptor> interceptors = new ArrayList<>(restTemplate.getInterceptors());
                if (interceptors.stream().noneMatch(CorrelationIdInterceptor.class::isInstance)) {
                    interceptors.add(interceptor);
                    restTemplate.setInterceptors(interceptors);
                }
            };
        }
    }

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(name = "org.springframework.orm.ObjectOptimisticLockingFailureException")
    static class JpaExceptionHandlerConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public JpaExceptionHandler jpaExceptionHandler(YastikaltiCoreProperties properties) {
            return new JpaExceptionHandler(properties);
        }
    }

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(name = {
            "org.springframework.data.jpa.domain.support.AuditingEntityListener",
            "jakarta.persistence.EntityManagerFactory"
    })
    @ConditionalOnBean(type = "jakarta.persistence.EntityManagerFactory")
    @EnableJpaAuditing
    static class JpaAuditingConfiguration {
    }
}
