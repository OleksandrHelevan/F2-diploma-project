package com.bricklayers.userservice.config;

import com.bricklayers.userservice.i18n.SupportedLocales;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.HeaderParameter;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

import java.util.ArrayList;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  LocalizationConfig
  @version  1.0.0
  @since 12.12.2026
*/
@Configuration
public class LocalizationConfig {

    @Bean
    public LocaleResolver localeResolver() {
        AcceptHeaderLocaleResolver resolver = new AcceptHeaderLocaleResolver();
        resolver.setSupportedLocales(SupportedLocales.ALL);
        resolver.setDefaultLocale(SupportedLocales.DEFAULT);
        return resolver;
    }

    @Bean
    public LocalValidatorFactoryBean validator(MessageSource messageSource) {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.setValidationMessageSource(messageSource);
        return validator;
    }

    @Bean
    OperationCustomizer acceptLanguageHeaderCustomizer() {
        return (operation, handlerMethod) -> {
            boolean documented = operation.getParameters() != null && operation.getParameters().stream()
                    .anyMatch(parameter -> "header".equals(parameter.getIn())
                            && HttpHeaders.ACCEPT_LANGUAGE.equalsIgnoreCase(parameter.getName()));
            if (!documented) {
                StringSchema schema = new StringSchema();
                schema.setEnum(new ArrayList<>(SupportedLocales.languageTags()));
                schema.setDefault(SupportedLocales.DEFAULT.toLanguageTag());
                operation.addParametersItem(new HeaderParameter()
                        .name(HttpHeaders.ACCEPT_LANGUAGE)
                        .required(false)
                        .description("Response language: en (default) or uk; any other value falls back to en")
                        .schema(schema));
            }
            return operation;
        };
    }
}
